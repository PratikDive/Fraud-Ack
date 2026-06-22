package com.I4C.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.I4C.Dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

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
    private final BankCode code;

    public ResponseEntity<?> layer0ProcessDispute(DisputeRequestDTO disputeRequest, String token) throws ServerDownException {
        
            String formattedDate = formatTransactionDate(disputeRequest.getTransactionDate());

        List<CbsStatementRowDto> statementRows =
                apiClient.fetchStatements(disputeRequest);
        MergedStatement mergedStatement =
                statementMergeService.mergeTransactions(statementRows);
        log.info("MergedStatement : " + mergedStatement);

            List<TransactionDTO> txnDtos = statementMergeService.convertToTransactionDTOs(mergedStatement.getTransactions());

            ResponseEntity<?> disputeResponse = layer0DisputeProcessor.layer0ProcessDispute(
                    token, disputeRequest, txnDtos);

            if (disputeResponse.getStatusCode().is2xxSuccessful() && disputeResponse.getBody() instanceof DisputeResponseDTO) {
                bankTransactionService.saveDisputeResponse((DisputeResponseDTO) disputeResponse.getBody(),  code.getCode());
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

}
