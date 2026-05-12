package com.I4C.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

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
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.DisputeResponseDTO;
import com.I4C.Dto.ErrorResponseDTO;
import com.I4C.Dto.HoldTransactionDTO;
import com.I4C.Dto.MoneyTransferDTO;
import com.I4C.Dto.SetHoldResponse;
import com.I4C.Dto.TransactionDTO;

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

		bankTransactionService.saveDisputeResponse(response, request.getBankCode());
		incidentDetailsDao.updateHoldFlagToProcessed(request.getRrnTransactionId(), request.getBankCode());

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

        // Separate lists for hold and statement
        List<Object> holdTxnList = new ArrayList<>();
        List<Object> statementTxnList = new ArrayList<>();

        TransactionDTO txnobj = transactions.stream()
        	    .filter(txn -> Objects.equals(txn.getRrn(), request.getRrnTransactionId()))
        	    .findFirst()
        	    .orElse(null);

        log.info("TransactionDTO txnobj : {}", txnobj);


		ResponseEntity<?> holdResult = putOnHold(token, request, txnobj);
        if (holdResult.getBody() instanceof ErrorResponseDTO) {
            return holdResult;
        }
        holdTxnList.add(holdResult.getBody());

        // Save hold response + update flag
        DisputeResponseDTO holdSaveResponse = new DisputeResponseDTO();
        if (holdTxnList != null && !holdTxnList.isEmpty()) {
            holdSaveResponse.setAcknowledgementNo(request.getAcknowledgementNo());
            holdSaveResponse.setJobId(request.getJobId());
            holdSaveResponse.setTransactions(holdTxnList);
            bankTransactionService.saveDisputeResponse(holdSaveResponse, request.getBankCode());
            incidentDetailsDao.updateHoldFlagToProcessed(request.getRrnTransactionId(), request.getBankCode());
        }

        // Step 2: Collect transactions if needed

        double shortfall = request.getDisputeAmount() - request.getBalance();
        double remainingShortfall = shortfall;
        double cumulativeDebit = 0.0;
        double txnAmount = 0.0;
        double disputeAmount = 0.0;
        boolean startCollecting = false;
        TransactionProcessorFactory processorFactory = new TransactionProcessorFactory(paymentServiceFactory);


        for (TransactionDTO txnObj : transactions) {
            if (!startCollecting
                    && txnObj.getRrn() != null
                    && txnObj.getRrn().equals(request.getRrnTransactionId()))
            {
                startCollecting = true;
            }
            if (startCollecting) {
                // Only process debit transactions once collecting has started
                if (txnObj.isDebit() && ! "N/A".equals(txnObj.getRrn()) || !"null".equalsIgnoreCase(txnObj.getRrn())) {
                    txnAmount = txnObj.getAmount();
                    disputeAmount = Math.min(txnAmount, remainingShortfall);
                    txnObj.setDisputeAmount(disputeAmount);
                    cumulativeDebit += txnObj.getAmount();

                    if (ProcessStatus.UNPROCESSED.getCode().equals(request.getStatementFlag())) {
                        TransactionProcessor<? extends BaseTransactionDTO> processor =
                                processorFactory.getProcessor(txnObj.getTransactionType());

                        log.info("Get processor : {}", processor.toString());

                        statementTxnList.add(processor.process(token, request, txnObj));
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
        response.setTransactions(statementTxnList);

        // Save final response + update flag
        bankTransactionService.saveDisputeResponse(response, request.getBankCode());
        incidentDetailsDao.updateStatementFlagToProcessed(request.getRrnTransactionId(),request.getBankCode());
        }
        
        return ResponseEntity.ok(response);
        
    }
}