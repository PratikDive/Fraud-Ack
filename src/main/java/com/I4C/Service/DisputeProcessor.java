package com.I4C.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.I4C.Dto.*;
import com.I4C.utils.ProcessStatus;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import com.I4C.Dao.AcknowledgmentCoreDetailsDao1;
import com.I4C.Dao.BaseTransactionDTO;
import com.I4C.Dao.HoldProcessor;
import com.I4C.Dao.IncidentDetailsDao;
import com.I4C.Dao.PaymentService;
import com.I4C.Dao.TransactionProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DisputeProcessor {
    private final HoldService holdService;
    private final PaymentServiceFactory paymentServiceFactory;
    private final BankTransactionService bankTransactionService;
    private final IncidentDetailsDao incidentDetailsDao;
    private final HoldTransactionProcessor holdTransactionProcessor;
    private final TransactionProcessorFactory transactionProcessorFactory;
    private final BankCode code;


    public ResponseEntity<?> processHoldOnly(String token, DisputeRequestDTO request, List<TransactionDTO> txnDtos) {
        TransactionDTO txnobj = txnDtos.stream()
                .filter(txn -> Objects.equals(txn.getRrn(), request.getRrnTransactionId()))
                .findFirst()
                .orElse(null);
        ResponseEntity<?> holdResult = putOnHold(token, request, txnobj);
        if (holdResult.getBody() instanceof ErrorResponseDTO) {
            return holdResult;
        }

        DisputeResponseDTO response = new DisputeResponseDTO();
        response.setAcknowledgementNo(request.getAcknowledgementNo());
        response.setJobId(request.getJobId());
        response.setTransactions(List.of(holdResult.getBody()));

        bankTransactionService.saveDisputeResponse(response, code.getCode());
        incidentDetailsDao.updateHoldFlagToProcessed(request.getRrnTransactionId(), code.getCode());

        return ResponseEntity.ok(response);
    }


    private ResponseEntity<?> putOnHold(String token, DisputeRequestDTO request, TransactionDTO txnObj) {

        if (ProcessStatus.UNPROCESSED.getCode().equals(request.getHoldFlag())) {
            // Apply hold if not already applied

            HoldTransactionDTO holdTxn = holdTransactionProcessor.process(token, request, txnObj);
            return ResponseEntity.ok(holdTxn);
        }
        return ResponseEntity.ok("Hold already applied");
    }


    public ResponseEntity<?> processDispute(String token, DisputeRequestDTO request, List<TransactionDTO> transactions) {
        DisputeResponseDTO response = new DisputeResponseDTO();
        response.setAcknowledgementNo(request.getAcknowledgementNo());
        response.setJobId(request.getJobId());
//        response.setTransactionDate(request.getTransactionDate());

        // Separate lists for hold and statement
        List<Object> holdTxnList = new ArrayList<>();
        List<Object> statementTxnList = new ArrayList<>();

        TransactionDTO txnobj = transactions.stream()
                .filter(txn -> Objects.equals(txn.getRrn(), request.getRrnTransactionId()))
                .findFirst()
                .orElse(null);

        log.info("TransactionDTO txnobj : {}", txnobj);


        ResponseEntity<?> holdResult = putOnHold(token, request, txnobj);
//        if (holdResult.getBody() instanceof ErrorResponseDTO) {
//            return holdResult;
//        }
        holdTxnList.add(holdResult.getBody());

        // Save hold response + update flag
        DisputeResponseDTO holdSaveResponse = new DisputeResponseDTO();
        if (holdTxnList != null && !holdTxnList.isEmpty()) {
            holdSaveResponse.setAcknowledgementNo(request.getAcknowledgementNo());
            holdSaveResponse.setJobId(request.getJobId());
            holdSaveResponse.setTransactions(holdTxnList);
            bankTransactionService.saveDisputeResponse(holdSaveResponse, code.getCode());
            incidentDetailsDao.updateHoldFlagToProcessed(request.getRrnTransactionId(), code.getCode());
        }

        // Step 2: Collect transactions if needed

        double shortfall = request.getDisputeAmount() - (request.getDrBalance() != null ? request.getDrBalance() : request.getBalance());
        double remainingShortfall = shortfall;
        double cumulativeDebit = 0.0;
        double txnAmount = 0.0;
        double disputeAmount = 0.0;
        boolean startCollecting = false;
//        TransactionProcessorFactory processorFactory = new TransactionProcessorFactory(paymentServiceFactory);
//        transactionProcessorFactory.getProcessor()

        for (TransactionDTO txnObj : transactions) {
//            log.info("Starting calculating the transaction for each RRN, currently for RRN :{}", txnObj.getRrn());

//            if (Objects.equals(txnObj.getTransactionType(), "AEPS")) {
//                log.warn("SKipping transaction for CHQ and AEPS");
//                continue;
//            }

            if (!startCollecting
                    && txnObj.getRrn() != null
                    && txnObj.getRrn().equals(request.getRrnTransactionId())) {
                startCollecting = true;
            }
            if (startCollecting) {
                // Only process debit transactions once collecting has started
//                if (txnObj.isDebit() && ! "N/A".equals(txnObj.getRrn()) || !"null".equalsIgnoreCase(txnObj.getRrn()))
                if (txnObj.getIsDebit()
                        && txnObj.getRrn() != null
                        && !"N/A".equals(txnObj.getRrn())
                        && !"null".equalsIgnoreCase(txnObj.getRrn())) {
                    txnAmount = txnObj.getAmount();
                    disputeAmount = Math.min(txnAmount, remainingShortfall);
                    txnObj.setDisputeAmount(disputeAmount);
                    cumulativeDebit += txnObj.getAmount();

                    if (ProcessStatus.UNPROCESSED.getCode().equals(request.getStatementFlag())) {
                        if (remainingShortfall < 500) {
                            txnObj.setTransactionType("less than 500");
                        }
                        log.info("Get processor : {}", txnObj.getTransactionType());
                        TransactionProcessor<? extends BaseTransactionDTO> processor =
                                transactionProcessorFactory.getProcessor(txnObj.getTransactionType());


                        statementTxnList.add(processor.process(token, request, txnObj));
                        log.info("Statement List : {}", statementTxnList);
                    }
                }
            }
            remainingShortfall -= disputeAmount;
            if (cumulativeDebit >= shortfall) {
                break;
            }
        }


        // Final response contains only statement transactions
        if (statementTxnList != null && !statementTxnList.isEmpty()) {
            log.info("Statement List1  : {}", statementTxnList);
            response.setTransactions(statementTxnList);

            log.info("Bank Code" + code.getCode());
            // Save final response + update flag
            bankTransactionService.saveDisputeResponse(response, code.getCode());
            incidentDetailsDao.updateStatementFlagToProcessed(request.getRrnTransactionId(), code.getCode());


        }

        return ResponseEntity.ok(response);

    }
}