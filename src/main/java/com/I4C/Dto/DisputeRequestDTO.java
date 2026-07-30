package com.I4C.Dto;

import lombok.Data;

import java.time.LocalDateTime;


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
    private LocalDateTime transactionDateTime;
    private double amount;
    private String checkBalance;
    private Double drBalance;

}
    

