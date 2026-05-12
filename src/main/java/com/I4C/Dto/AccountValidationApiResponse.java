package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AccountValidationApiResponse<T> {
	private String status;
	private String message;
	private T response;
	private int error;
}


//@Data
//class ErrorResponse {
//	private String master;
//	private String object;
//	private String error;
//	private int errorCode;
//	private String errorMessage;
//	private int supOverRide;
//}