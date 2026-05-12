package com.I4C.Dao;

import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TransactionDTO;

public interface TransactionProcessor<T extends BaseTransactionDTO> {
    T process(String token, DisputeRequestDTO request, TransactionDTO txn);
}
