package com.I4C.exception;

public class LienAlreadyExistException extends RuntimeException implements ApiException {
	private final String errorCode;
	public LienAlreadyExistException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
	
}
