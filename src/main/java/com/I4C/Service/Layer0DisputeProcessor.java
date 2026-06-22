package com.I4C.Service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.I4C.Dao.BaseTransactionDTO;
import com.I4C.Dao.HoldProcessor;
import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.DisputeResponseDTO;
import com.I4C.Dto.ErrorResponseDTO;
import com.I4C.Dto.HoldTransactionDTO;
import com.I4C.Dto.TransactionDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class Layer0DisputeProcessor {

    private final PaymentServiceFactory paymentServiceFactory;
    private final TransactionProcessorFactory transactionProcessorFactory;
    

        
    

    public ResponseEntity<?> layer0ProcessDispute(String token, DisputeRequestDTO request, List<TransactionDTO> transactions) {
        DisputeResponseDTO response = new DisputeResponseDTO();
        response.setAcknowledgementNo(request.getAcknowledgementNo());
        response.setJobId(request.getJobId());

        List<Object> txnList = new ArrayList<>();

            boolean startCollecting = false;

//            TransactionProcessorFactory processorFactory = new TransactionProcessorFactory(paymentServiceFactory);

            for (TransactionDTO txnObj : transactions) {
                if (txnObj.getRrn() != null && txnObj.getRrn().equals(request.getRrnTransactionId())) {
                    startCollecting = true;
                }

                if (startCollecting && txnObj.getIsDebit()) {
                    
                    TransactionProcessor<? extends BaseTransactionDTO> processor = transactionProcessorFactory.getProcessor(txnObj.getTransactionType());
                    BaseTransactionDTO transferTxn = processor.process(token, request, txnObj);
                    txnList.add(transferTxn);

                    
                }
            }
            response.setTransactions(txnList);
            return ResponseEntity.ok(response);
        }


    }




