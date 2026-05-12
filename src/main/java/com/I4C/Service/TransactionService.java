package com.I4C.Service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.I4C.Dto.Coll;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.DisputeResponseDTO;
import com.I4C.Dto.ErrorResponseDTO;
import com.I4C.Dto.MergedStatement;
import com.I4C.Dto.MergedTransaction;
import com.I4C.Dto.NewPrintStatementData;
import com.I4C.Dto.StatementRequest;
import com.I4C.Dto.StatementResponse;
import com.I4C.Dto.TokenResponseDto;
import com.I4C.Dto.TransactionDTO;
import com.I4C.exception.ServerDownException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {
    private final DisputeProcessor disputeProcessor;
    private final TokenService tokenService;
    private final StatementApiClient apiClient;
    private final StatementMergeService statementMergeService;

  //ONLY HOLD
    public ResponseEntity<?> processOnlyHoldStatement(DisputeRequestDTO request, String token)  {
                    // Always build statements first to get txnDtos
            StatementRequest statementRequest = buildStatementRequest(request);
            StatementResponse response = fetchStatementsWithRetry(token, statementRequest, request);

        
            MergedStatement mergedStatement = statementMergeService.mergeTransactions(response);
            List<TransactionDTO> txnDtos = statementMergeService.convertToTransactionDTOs(mergedStatement.getTransactions());

            // Delegate to disputeProcessor with txnDtos
            return disputeProcessor.processHoldOnly(token, request, txnDtos);

        } 
    

    
    //HOLD + STATEMENT
    public ResponseEntity<?> processDispute(DisputeRequestDTO disputeRequest, String token) {
        try {
            
            if ("UNPROCESSED".equals(disputeRequest.getStatementFlag())) {
                // Statements not yet fetched → run full statement flow
                StatementRequest statementRequest = buildStatementRequest(disputeRequest);
                StatementResponse response = fetchStatementsWithRetry(token, statementRequest, disputeRequest);
//                log.info("Statement Response : {}", response);
                if (response.getResponse() == null) {
                	log.info("STATEMENT API  :- {}", response.getStatus(), response.getMessage(), response.getError());
                    return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                            .body(new ErrorResponseDTO(response.getStatus(), response.getMessage(), response.getError()));
                }

                MergedStatement mergedStatement = statementMergeService.mergeTransactions(response);
                List<TransactionDTO> txnDtos = statementMergeService.convertToTransactionDTOs(mergedStatement.getTransactions());

                // Process dispute with transactions
                return disputeProcessor.processDispute(token, disputeRequest, txnDtos);
            } else {
                // If statementFlag is not "N", dispute flow is not applicable without statements
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponseDTO("ALREADY PROCESSED", "Statement already processed or not applicable", 400));
            }

        } catch (IllegalStateException ex) {
        	log.info("STATEMENT API  :- {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponseDTO("FAILED", "Illegal state: " + ex.getMessage(), 400));
        }
    }
    
    
    //STATEMENT REQUEST
    private StatementRequest buildStatementRequest(DisputeRequestDTO disputeRequest) {
        StatementRequest request = new StatementRequest();

        // Parse transactionDate (assuming format yyyy-MM-dd)
        LocalDate txnDate = LocalDate.parse(disputeRequest.getTransactionDate());

        // Calculate one day before and one day after
        LocalDate dt1 = txnDate.minusDays(1);
        LocalDate dt2 = txnDate.plusDays(1);

        // Format as ddMMyyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");

        request.setAcctNum1(disputeRequest.getAccountNumber());
        request.setDt1(dt1.format(formatter));
        request.setDt2(dt2.format(formatter));
//        request.setDt1("19042026"); // TODO: make dynamic
//        request.setDt2("19042026");
        return request;
    }

    
    //FETCH STATEMENT
    private StatementResponse fetchStatementsWithRetry(String token, StatementRequest request, DisputeRequestDTO disputeRequest) {
        try {
            return apiClient.fetchStatements(token, request);
        } catch (WebClientResponseException.Unauthorized e) {
            tokenService.invalidateToken();
            token = tokenService.getToken(disputeRequest);
            return apiClient.fetchStatements(token, request);
        }
    }
}
