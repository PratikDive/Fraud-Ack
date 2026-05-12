package com.I4C.Dto;

import java.time.LocalDateTime;

import com.I4C.Dao.BaseTransactionDTO;

import lombok.Data;

@Data
public class AEPSTransactionDTO implements BaseTransactionDTO {

    public String rootAccountNumber;
    public String rootRrnTransactionId;
    public int rootBankId;
    public String rrnTransactionId;
    public double amount;
    public double disputedAmount;
    public String remarks;
    public String txnType;
    public int txnTypeId;
    public String statusCode;
    public double rootEffectiveBalance;
    public String rootIfscCode;
    public String phoneNumber;
    public String email;
    public String panNumber;
    public LocalDateTime transactionDatetime; // optional if you want to parse timestamp
    
}
