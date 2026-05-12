package com.I4C.exception;

public class UnauthorizedAccessTokenException extends RuntimeException implements ApiException {
	private final String errorCode;
	public UnauthorizedAccessTokenException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
	
}
