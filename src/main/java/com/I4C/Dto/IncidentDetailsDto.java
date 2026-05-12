package com.I4C.Dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class IncidentDetailsDto {
//	private Long id;
//	private String first6digit;
//	private String last4digit;
//	private int cardlength;
//	private double amount;
//	private String rrn;
//	private String transactionDate;
//	private String transactionTime;
//	private double disputedAmount;
//	private int layer;
//	private LocalDateTime createdAt;
//	private String errorResponseCode;
//	private String errorMessage;
//	private String responseFlag;
	

    private Long id;
    private Double amount;
    private Integer cardlength;
    private Double disputedAmount;
    private String first6digit;
    private String last4digit;
    private Integer layer;
    private String rrn;
    private String transactionDate;  
    private String transactionTime;  
    private Long ackId;
    private LocalDateTime createdAt;          // TIMESTAMP(6)
    private String jobId;
    private LocalDateTime transactionDatetime; // TIMESTAMP(6)
    private String acknowledgementNo;
}
