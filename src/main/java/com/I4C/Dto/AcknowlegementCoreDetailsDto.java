package com.I4C.Dto;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class AcknowlegementCoreDetailsDto {
//	private Long id;
//	private String acknowledgementNo;
//	private String subCategory;
//	private String requestor;
//	private String modeOfPayment;
//	private String payerBank;
//	private Integer payerBankCode;
//	private String payerMobileNumber;
//	private String payerAccountNumber;
//	private String state;
//	private String district;
//	private String transactionType;
//	private Double transactionAmount;
//	private LocalDateTime transactionDate;
//	private String remarks;
//	private LocalDate createdAt;
//	private String errorResponseCode;
//	private String errorMessage;
//	private Character responseFlag; 
//	private String jobId;
//	private String wallet;

	private Long id;
	private String acknowledgementNo;
	private String subCategory;
	private String requestor;
	private String modeOfPayment;
	private String payerBank;
	private Integer payerBankCode;
	private String payerMobileNumber;
	private String payerAccountNumber;
	private String state;
	private String district;
	private String transactionType;
	private Double transactionAmount;
	private Timestamp transactionDate; // DATE// → // LocalDate
	private String remarks;
	private LocalDateTime createdAt; // TIMESTAMP → LocalDateTime
	private String errorResponseCode;
	private String errorMessage;

	private Character responseFlag; // CHAR(1) → String
	private List<IncidentDetailsDto> incidents;
	private String jobId;
	private String wallet;
	private String holdFlag;
	private String statementFlag;
}