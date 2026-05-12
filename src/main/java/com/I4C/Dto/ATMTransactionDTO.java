package com.I4C.Dto;

import java.time.LocalDateTime;

import com.I4C.Dao.BaseTransactionDTO;

import lombok.Data;

@Data
public class ATMTransactionDTO implements BaseTransactionDTO {

    private String rootAccountNumber;
    private String rootRrnTransactionId;
    private int rootBankId;
    private double amount;
    private LocalDateTime transactionDatetime;
    private double disputedAmount;
    private String remarks;
    private String atmId;
    private String placeOfAtm;
    private String atmOfBank;
    private String txnType;
    private int txnTypeId;
    private String statusCode;
    private double rootEffectiveBalance;
    private String phoneNumber;
    private String email;
    private String panNumber;
    private String rootIfscCode;

}
