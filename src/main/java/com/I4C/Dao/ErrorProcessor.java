package com.I4C.Dao;

import com.I4C.Dto.DisputeErrorResponseDTO;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TransactionDTO;

public interface ErrorProcessor <T extends BaseTransactionDTO> {
	DisputeErrorResponseDTO processFailure(DisputeRequestDTO request, String remarks, String statusCode);
}

