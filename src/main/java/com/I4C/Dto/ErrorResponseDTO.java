package com.I4C.Dto;

import lombok.Data;

@Data
public class ErrorResponseDTO {
	private String status; 
	private String message; 
	private int errorCode;

    public ErrorResponseDTO() {}

    public ErrorResponseDTO(String status, String message, int errorCode) {
        this.errorCode = errorCode;
        this.message = message;
        this.status = status;
    }

}
