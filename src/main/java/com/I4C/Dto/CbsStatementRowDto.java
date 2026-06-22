package com.I4C.Dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class CbsStatementRowDto {

    private String    acctNo;
    private BigDecimal recNo;
    private LocalDate tranDate;
    private LocalDate postDate;
    private String    brchNo;
    private BigDecimal postTime;
    private BigDecimal jrnlNo;     // ← grouping key: same JRNL_NO = same transaction
    private int       tranType;    // 1 = financial row, 20 = narration row
    private String    trnCode;
    private BigDecimal amount;     // negative = DEBIT, positive = CREDIT
    private BigDecimal balance;
    private BigDecimal arrears;
    private String    narration;   // UPI/IMPS/RTGS/NEFT info lives here in TRAN_TYPE=20
    private String    ifscCode;
    private String    amountType;  // "DEBIT" or "CREDIT"
    private String chqNo;

}