package com.I4C.Dto;

import java.time.LocalDateTime;

import com.I4C.Dao.BaseTransactionDTO;

import lombok.Data;

@Data
public class HoldTransactionDTO implements BaseTransactionDTO

{
    private String rootAccountNumber;
    private String rootRrnTransactionId;
    private int rootBankId;
    private String ifscCode;
    private double amount;
    private LocalDateTime transactionDatetime;
    private String remarks;
    private String txnType = "Transaction Put on Hold";
    private int txnTypeId = 1;
    private String statusCode = "00";
    private double rootEffectiveBalance;
    private String rootIfscCode;
    private String phoneNumber;
    private String email;
    private String panNumber;
    private String cbsCustNum;
    private String type;
    private double disputedAmount;
    

    // Getters/Setters
}
