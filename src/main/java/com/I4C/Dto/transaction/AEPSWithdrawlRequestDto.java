package com.I4C.Dto.transaction;

import lombok.Data;

@Data
public class AEPSWithdrawlRequestDto {
	private String rootAccountNumber;

	private String rootRrnTransactionId;

	private Integer rootBankid;

	private String rrnTransactionId;

	private float amount;

	private float disputedAmount;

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
