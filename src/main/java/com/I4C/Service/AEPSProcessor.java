package com.I4C.Service;

import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.AEPSTransactionDTO;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.POSTransactionDTO;
import com.I4C.Dto.TransactionDTO;
import org.springframework.stereotype.Service;

@Service
public class AEPSProcessor implements TransactionProcessor<AEPSTransactionDTO> {
    @Override
    public AEPSTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txn) {
		return null;
        // build and return ATMTransactionDTO
    }
}