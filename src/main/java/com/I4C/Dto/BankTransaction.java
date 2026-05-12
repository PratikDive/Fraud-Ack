package com.I4C.Dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BankTransaction {

    private String acknowledgementNo;
    private String jobId;
    private String rrnTransactionId;
    private String rootRrnTransactionId;
    private Integer txnTypeId;
    private String txnType;
    private String statusCode;
    private LocalDateTime transactionDatetime;
    private LocalDateTime withdrawalDate;
    private BigDecimal amount;
    private BigDecimal disputedAmount;
    private BigDecimal rootEffectiveBalance;
    

    // Account & Bank Info
    private String payeeBank;
    private Integer payeeBankCode;
    private String payeeAccountNumber;
    private String rootAccountNumber;
    private Integer rootBankId;
    private String ifscCode;
    private String rootIfscCode;

    // Customer Info
    private String phoneNumber;
    private String email;
    private String panNumber;

    // ATM Specific
    private String atmId;
    private String placeOfAtm;
    private String atmOfBank;

    // POS Specific
    private String mid;
    private String tid;
    private String approvalCode;
    private String merchantName;
    private String posTransactionId;

    // Cheque Specific
    private String chequeNo;
    private String withdrawalLocation;
    private String managerName;
    private String managerNumber;

    // AEPS Specific
    private String aepsRrnTransactionId;

    // General
    private String remarks;
    private String type;
    private LocalDateTime lastUpdatedTime;
    private String cbsCustNum;

    // getters and setters
}
