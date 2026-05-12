package com.I4C.exception;


public class ServerDownException extends RuntimeException implements ApiException {
	private final String errorCode;
	public ServerDownException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
	

}
