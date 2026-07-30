package com.I4C.exception;

public class TokenNullException extends RuntimeException implements ApiException{

    private final String errorCode;

    public TokenNullException(String errorCode, String description) {
        super(description);
        this.errorCode =errorCode;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}
