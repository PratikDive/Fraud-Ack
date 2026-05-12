package com.I4C.Dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.I4C.Dao.BaseTransactionDTO;

import lombok.Data;

@Data
public class ErrorTransactionDTO implements BaseTransactionDTO {
    private String rootRrnTransactionId;
    private int rootBankid;
    private String rootAccountNumber;
    private BigDecimal amount;
    private LocalDateTime transactionDatetime;
    private BigDecimal disputedAmount;
    private String remarks;
    private String statusCode;
}