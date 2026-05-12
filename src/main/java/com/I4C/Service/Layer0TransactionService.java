package com.I4C.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.DisputeResponseDTO;
import com.I4C.Dto.ErrorResponseDTO;
import com.I4C.Dto.MergedStatement;
import com.I4C.Dto.StatementRequest;
import com.I4C.Dto.StatementResponse;
import com.I4C.Dto.TransactionDTO;
import com.I4C.exception.ServerDownException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class Layer0TransactionService {

    private final DisputeProcessor disputeProcessor;
    private final BankTransactionService bankTransactionService;
    private final TokenService tokenService;
    private final StatementApiClient apiClient;
    private final StatementMergeService statementMergeService;
    private final Layer0DisputeProcessor layer0DisputeProcessor;

    public ResponseEntity<?> layer0ProcessDispute(DisputeRequestDTO disputeRequest, String token) throws ServerDownException {
        
            String formattedDate = formatTransactionDate(disputeRequest.getTransactionDate());

            StatementRequest statementRequest = buildStatementRequest(disputeRequest, formattedDate);

            StatementResponse response = fetchStatementsWithToken(statementRequest, disputeRequest);

            if (response.getResponse() == null) {
                log.error("Statement API failed: Status={}, Message={}", response.getStatus(), response.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body(new ErrorResponseDTO(response.getStatus(), response.getMessage(), response.getError()));
            }

            MergedStatement mergedStatement = statementMergeService.mergeTransactions(response);
            List<TransactionDTO> txnDtos = statementMergeService.convertToTransactionDTOs(mergedStatement.getTransactions());

            ResponseEntity<?> disputeResponse = layer0DisputeProcessor.layer0ProcessDispute(
                    token, disputeRequest, txnDtos);

            if (disputeResponse.getStatusCode().is2xxSuccessful() && disputeResponse.getBody() instanceof DisputeResponseDTO) {
                bankTransactionService.saveDisputeResponse((DisputeResponseDTO) disputeResponse.getBody(), disputeRequest.getBankCode());
            }

            return disputeResponse;

        
    }

    private String formatTransactionDate(String transactionDateStr) {
        LocalDate transactionDate = LocalDate.parse(transactionDateStr);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
        return transactionDate.format(formatter);
    }

    private StatementRequest buildStatementRequest(DisputeRequestDTO disputeRequest, String formattedDate) {
        StatementRequest statementRequest = new StatementRequest();
        statementRequest.setAcctNum1(disputeRequest.getAccountNumber());
        // Example: using dynamic date range, adjust as needed
        statementRequest.setDt1(formattedDate);
        statementRequest.setDt2(formattedDate);
        return statementRequest;
    }

    private StatementResponse fetchStatementsWithToken(StatementRequest statementRequest, DisputeRequestDTO disputeRequest) throws ServerDownException {
        String token = tokenService.getToken(disputeRequest);
        try {
            return apiClient.fetchStatements(token, statementRequest);
        } catch (WebClientResponseException.Unauthorized e) {
            log.warn("Token expired. Refreshing...");
            tokenService.invalidateToken();
            token = tokenService.getToken(disputeRequest);
            return apiClient.fetchStatements(token, statementRequest);
        }
    }
}
