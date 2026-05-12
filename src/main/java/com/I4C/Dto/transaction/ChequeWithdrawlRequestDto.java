package com.I4C.Dto.transaction;

import java.util.Date;

import lombok.Data;

@Data
public class ChequeWithdrawlRequestDto {
	private String rootAccountNumber;

	private String rootRrnTransactionId;

	private Integer rootBankid;

	private String payeeAccountNumber;

	private String ifscCode;

	private String chequeNo;

	private float amount;

	private float disputedAmount;

	private String withdrawalLocation;

	private String managerName;

	private String managerNumber;

	private Date transactionDatetime;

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
