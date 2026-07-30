package com.I4C.Service;

import com.I4C.Dao.TransactionProcessor;
import com.I4C.Dto.*;
import com.I4C.exception.ServerDownException;
import com.I4C.utils.I4CErroRequestMapping;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AEPSProcessor implements TransactionProcessor<AEPSTransactionDTO> {

     private final I4CErroRequestMapping i4cErroRequestMapping;

    @Override
    public AEPSTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txn) {

        try {
            throw new ServerDownException("60002", "AEPS SERVICE UNAVAILABLE");
        } catch (ServerDownException e) {
        return null;
        }

//        return null;
        // build and return ATMTransactionDTO
    }
}