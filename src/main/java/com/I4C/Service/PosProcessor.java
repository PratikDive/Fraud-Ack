package com.I4C.Service;

import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.POSTransactionDTO;
import com.I4C.Dto.TransactionDTO;
import org.springframework.stereotype.Service;

@Service
public class PosProcessor implements TransactionProcessor<POSTransactionDTO> {
    @Override
    public POSTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txn) {



        return null;
        // build and return ATMTransactionDTO
    }
}