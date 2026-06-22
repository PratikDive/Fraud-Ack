package com.I4C.Dao;

import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.ImpsApiResponseDto;
import com.I4C.Dto.TransactionDTO;
import com.I4C.Dto.TransactionResponseDTO;
import org.apache.commons.lang3.tuple.Pair;

public interface PaymentService {
    TransactionResponseDTO fetchAccountAndIfsc(
            String token,
            TransactionDTO transactionDTO,
            DisputeRequestDTO request
    );
}
