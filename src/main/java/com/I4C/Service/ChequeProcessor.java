package com.I4C.Service;

import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.CHQTransactionDTO;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TransactionDTO;

public class ChequeProcessor implements TransactionProcessor<CHQTransactionDTO> {
    @Override
    public CHQTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txn) {
		return null;
        // build and return ATMTransactionDTO
    }
}