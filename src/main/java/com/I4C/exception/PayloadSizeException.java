package com.I4C.exception;

public class PayloadSizeException extends RuntimeException implements ApiException {
	private final String errorCode;
	public PayloadSizeException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
}
