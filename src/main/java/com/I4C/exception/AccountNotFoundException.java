package com.I4C.exception;

public class AccountNotFoundException extends RuntimeException implements ApiException
{
	private final String errorCode;
	public AccountNotFoundException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
	

}
