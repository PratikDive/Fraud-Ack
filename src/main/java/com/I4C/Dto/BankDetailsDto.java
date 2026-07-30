package com.I4C.Dto;

import lombok.Data;

@Data

public class BankDetailsDto {

	private String ID;
	private int bankCode;
	private String bankName;
	private String status;
	private String bankUrlCode;
	private String cbsJdbcUrl;
	private String cbsUsername;
	private String cbsPassword;
	private String cbsSID;
	private String instNo;

	private String tokenUrl;
	private String balanceUrl;
	private String accountValidationUrl;
	private String holdUrl;

	private String impsUrl;
	private String impsTenant;

	private String upiMobileWareUrl;
	private String upiOliveUrl;
	private String upiMobileWareHeader;

	private String neftUrl;
	private String neftIfscUrl;

	private String rtgsUrl;
	private String rtgsIfscUrl;

	private String utrUrl;
	private String atmUrl;

}
