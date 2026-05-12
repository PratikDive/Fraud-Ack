package com.I4C.Dto;

import java.time.LocalDateTime;

import com.I4C.Dao.BaseTransactionDTO;

import lombok.Data;

@Data
public class MoneyTransferDTO implements BaseTransactionDTO {
    private String rrnTransactionId;
    private String payeeBank;
    private int payeeBankCode;
    private String payeeAccountNumber;
    private double amount;
    private LocalDateTime transactionDatetime;
    private double disputedAmount;
    private String ifscCode;
    private String txnType = "Money Transfer To";
    private int txnTypeId = 3;
    private String phoneNumber;
    private String email;
    private String panNumber;
    private String rootAccountNumber;
    private String rootRrnTransactionId;
    private int rootBankId;
    private String statusCode = "00";
    private String remarks;
    private double rootEffectiveBalance;
    private String rootIfscCode;
    private String type;

    // Getters/Setters
}
