package com.I4C.Dto;

import java.time.LocalDateTime;

import com.I4C.Dao.BaseTransactionDTO;

import lombok.Data;

@Data
public class CHQTransactionDTO implements BaseTransactionDTO {

    private String rootAccountNumber;
    private String rootRrnTransactionId;
    private int rootBankId;
    private String payeeAccountNumber;
    private String ifscCode;
    private String chequeNo;
    private LocalDateTime withdrawalDate;
    private double amount;
    private double disputedAmount;
    private String withdrawalLocation;
    private String managerName;
    private String managerNumber;
    private String remarks;
    private String txnType;
    private int txnTypeId;
    private String statusCode;
    private double rootEffectiveBalance;
    private String rootIfscCode;
    private String phoneNumber;
    private String email;
    private String panNumber;


}
