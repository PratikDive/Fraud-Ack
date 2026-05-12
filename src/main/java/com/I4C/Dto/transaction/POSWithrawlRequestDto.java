package com.I4C.Dto.transaction;

import java.util.Date;

import lombok.Data;


@Data
public class POSWithrawlRequestDto {
	private String rootAccountNumber;

	private String rootRrnTransactionId;

	private Integer rootBankid;

	private float amount;

	private float disputedAmount;

	private Date transactionDatetime;

	private String mid;

	private String tid;

	private String approvalCode;

	private String merchantName;

	private String posTransactionId;

	private String txnType;

	private Integer txnTypeId;

	private String statusCode;

	private float rootEffectiveBalance;

	private String rootIfscCode;

	private String phoneNumber;

	private String email;

	private String panNumber;

	private String remarks;
}
