package com.I4C.Dto;

import lombok.Data;

@Data
public class AccountValidationErrorResDto {

	private String master;
	private String object;
	private String error;
	private int errorCode;
	private String errorMessage;
	private int supOverRide;
}
