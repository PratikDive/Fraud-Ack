package com.I4C.Dto;

import lombok.Data;


@Data
public class DisputeRequestDTO {
	private Long id;
    private String accountNumber;
    private String ifscCode;
    private double balance;
    private double disputeAmount;
    private String rrnTransactionId; // NEW field to identify the disputed transaction
    private String transactionDate;
    private String acknowledgementNo;
    private String jobId;
    private String holdFlag;
    private String statementFlag;
    private String mobileNumber;
    private String panNumber;
    private String bankName;
    private int bankCode;
}
    

