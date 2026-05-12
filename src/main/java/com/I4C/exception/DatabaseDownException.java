package com.I4C.exception;

public class DatabaseDownException extends RuntimeException implements ApiException {
	private final String errorCode;
	public DatabaseDownException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
}
