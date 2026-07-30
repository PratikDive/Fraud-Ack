package com.I4C.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.I4C.Dao.ErrorProcessor;
import com.I4C.Dto.DisputeErrorResponseDTO;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.ErrorTransactionDTO;

@Service
public class ApiFailureProcessor implements ErrorProcessor<ErrorTransactionDTO> {

    @Autowired
    private BankTransactionService bankTransactionService;

    public DisputeErrorResponseDTO processFailure(DisputeRequestDTO request, String remarks, String statusCode) {
        ErrorTransactionDTO txn = new ErrorTransactionDTO();
        txn.setRootRrnTransactionId(request.getRrnTransactionId());
        txn.setRootBankid(request.getBankCode());
        txn.setRootAccountNumber(request.getAccountNumber());
        txn.setAmount(BigDecimal.valueOf(request.getBalance()));
        txn.setDisputedAmount(BigDecimal.valueOf(request.getDisputeAmount()));
        txn.setTransactionDatetime(LocalDateTime.now());
        txn.setRemarks(remarks);
        txn.setStatusCode(statusCode);

        // Wrap into DisputeErrorResponseDTO
        DisputeErrorResponseDTO errorResponse = new DisputeErrorResponseDTO();
        errorResponse.setAcknowledgementNo(request.getAcknowledgementNo());
        errorResponse.setJobId(request.getJobId());
        errorResponse.setTransactions(java.util.Collections.singletonList(txn));

        // Persist
        bankTransactionService.saveErrorResponse(errorResponse, request.getBankCode());

        return errorResponse;
    }


    public void processFailure(DisputeRequestDTO request, String message, int i) {
        // TODO Auto-generated method stub

    }
}
