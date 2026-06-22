package com.I4C.Dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class CbsChequeBeneficiaryDto {

    private LocalDate journalDate;
    private BigDecimal instrAmt;
    private String acctNo;
    private String issueBrch;
    private String tellerName;
    private String chqNo;
    private String ifscCode;
    private String brName;
    private String payeeBrch;
    private String payeeName;
}