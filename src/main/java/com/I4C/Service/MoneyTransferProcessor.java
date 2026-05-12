package com.I4C.Service;

import com.I4C.Dto.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;

import com.I4C.Dao.PaymentService;
import com.I4C.Dao.TransactionProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
@RequiredArgsConstructor
public class MoneyTransferProcessor implements TransactionProcessor<MoneyTransferDTO> {

    private final PaymentServiceFactory paymentServiceFactory;

    @Override
    public MoneyTransferDTO process(String token, DisputeRequestDTO request, TransactionDTO txnObj) {
        MoneyTransferDTO transferTxn = new MoneyTransferDTO();
        transferTxn.setRrnTransactionId(txnObj.getRrn());
        transferTxn.setPayeeBank("SBI");
        transferTxn.setPayeeBankCode(36);

        if ("NEFT".equalsIgnoreCase(txnObj.getTransactionType()) 
            || "RTGS".equalsIgnoreCase(txnObj.getTransactionType())
        || "IMPS".equalsIgnoreCase(txnObj.getTransactionType())
        || "UPI".equalsIgnoreCase((txnObj.getTransactionType()))){
            
            PaymentService service = paymentServiceFactory.getService(txnObj.getTransactionType());
            TransactionResponseDTO accountAndIfsc = service.fetchAccountAndIfsc(token, txnObj);
            transferTxn.setPayeeAccountNumber(accountAndIfsc.getAccountNumber());
            transferTxn.setIfscCode(accountAndIfsc.getIfsc());
            if(accountAndIfsc.getBank() != null) {
                transferTxn.setPayeeBank(accountAndIfsc.getBank());
            }
        }

        transferTxn.setAmount(txnObj.getAmount());
        transferTxn.setTransactionDatetime(txnObj.getTransactionDate());
        transferTxn.setDisputedAmount(txnObj.getDisputeAmount());
        transferTxn.setPhoneNumber(request.getMobileNumber());
        transferTxn.setEmail("NA");
        transferTxn.setPanNumber(request.getPanNumber());
        transferTxn.setRootAccountNumber(request.getAccountNumber());
        transferTxn.setRootRrnTransactionId(request.getRrnTransactionId());
        transferTxn.setRootBankId(request.getBankCode());
        transferTxn.setRemarks("NULL");
        transferTxn.setRootEffectiveBalance(request.getBalance());
        transferTxn.setRootIfscCode(request.getIfscCode());
        transferTxn.setType(txnObj.getTransactionType());
        transferTxn.setRootIfscCode(request.getIfscCode());


        return transferTxn;
    }
}