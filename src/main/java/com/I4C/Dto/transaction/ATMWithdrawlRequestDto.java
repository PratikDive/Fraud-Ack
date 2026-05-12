package com.I4C.Dto.transaction;

import java.util.Date;

import lombok.Data;


@Data
public class ATMWithdrawlRequestDto {
	private String rootAccountNumber;

	private String rootRrnTransactionId;

	private int rootBankid;

	private float amount;

	private float disputedAmount;

	private Date transactionDatetime;

	private String atmId;

	private String placeOfAtm;

	private String atmOfBank;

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
