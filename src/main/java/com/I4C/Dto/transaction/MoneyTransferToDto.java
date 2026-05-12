package com.I4C.Dto.transaction;

import java.util.Date;

import lombok.Data;

@Data
public class MoneyTransferToDto {
	private String rrnTransactionId;

	private String payeeBank;

	private int payeeBankCode;

	private String payeeAccountNumber;

	private float amount;

	private Date transactionDatetime;

	private double disputedAmount;

	private String ifscCode;

	private String txnType;

	private int txnTypeId;

	private String phoneNumber;

	private String email;

	private String panNumber;

	private String rootAccountNumber;

	private String rootRrnTransactionId;

	private int rootBankid;

	private long rootEffectiveBalance;

	private String rootIfscCode;

	private String statusCode;

	private String remarks;
}
