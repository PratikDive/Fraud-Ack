package com.I4C.Service;

import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.LessThan500Dto;
import com.I4C.Dto.TransactionDTO;
import org.springframework.stereotype.Service;

@Service
public class LessThan500Processor implements TransactionProcessor<LessThan500Dto> {

    @Override
    public LessThan500Dto process(String token, DisputeRequestDTO request, TransactionDTO txn) {
        LessThan500Dto lessThan500Dto = new LessThan500Dto();
        lessThan500Dto.setAmount(txn.getAmount());
        lessThan500Dto.setDisputedAmount(txn.getDisputeAmount());
        lessThan500Dto.setPanNumber(request.getPanNumber());
        lessThan500Dto.setEmail("NA");
        lessThan500Dto.setRootAccountNumber(request.getAccountNumber());
        lessThan500Dto.setRootRrnTransactionId(request.getRrnTransactionId());
        lessThan500Dto.setRootBankId(request.getBankCode());
        lessThan500Dto.setRemarks("");
        lessThan500Dto.setRootEffectiveBalance(txn.getAmount());
        lessThan500Dto.setRootIfscCode(request.getIfscCode());
        lessThan500Dto.setPhoneNumber(request.getMobileNumber());
        return lessThan500Dto;
    }
}
