package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class BalanceEnquiryRequestDto {
	
	@JsonProperty("AcctNum")
	private long acctNum;
	@JsonProperty("EnquiryOptn1")
	private String enquiryOptn1;
	@JsonProperty("DfltInt1")
	private int dfltInt1;
	@JsonProperty("DfltInt2")
	private int dfltInt2;
	@JsonProperty("DfltStr1")
	private String dfltStr1;
}
