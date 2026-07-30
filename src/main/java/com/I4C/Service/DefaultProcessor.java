package com.I4C.Service;

import com.I4C.Dao.BaseTransactionDTO;
import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TransactionDTO;

public class DefaultProcessor implements TransactionProcessor<BaseTransactionDTO> {

    @Override
    public BaseTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txn) {
        throw new UnsupportedOperationException(
                "Transaction type not supported: " + (txn != null ? txn.getTransactionType() : "UNKNOWN")
        );
    }
}
