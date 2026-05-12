package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
@Builder
public  class ErrorDetailDto {
	private int errorCode;
	private String errorMessage;
	private String exception;
	
}