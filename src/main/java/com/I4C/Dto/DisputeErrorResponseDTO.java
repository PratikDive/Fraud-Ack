package com.I4C.Dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.I4C.Dao.BaseTransactionDTO;

import lombok.Data;

@Data
public class DisputeErrorResponseDTO implements BaseTransactionDTO {
    private String acknowledgementNo;
    private String jobId;
    private List<ErrorTransactionDTO> transactions;



}