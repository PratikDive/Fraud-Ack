package com.I4C.exception;

public class EncryptionDecryptionException extends RuntimeException implements ApiException
{
	private final String errorCode;
	public EncryptionDecryptionException(String errorCode, String description) {
		super(description);
		this.errorCode =errorCode;
	}
	public String getErrorCode() {
		return errorCode;
	}
	
}
