package com.I4C.Dto;

import lombok.Data;

@Data
public class TokenResponseDto {
	private String status;
	private String message;
	private String response;
	private int error;
}
