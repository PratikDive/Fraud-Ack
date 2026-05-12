package com.I4C.exception;

public class InsufficientBalanceException extends RuntimeException implements ApiException{
	private final String errorCode;
	public InsufficientBalanceException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
	
}
