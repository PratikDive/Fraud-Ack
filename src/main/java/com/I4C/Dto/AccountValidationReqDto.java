package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccountValidationReqDto {
	
	
	@JsonProperty("AccntNum1")
	private String accntNum1;

}
