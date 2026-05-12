package com.I4C.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RrnValidationRequestDto {
	@JsonProperty("RRNUMBER") 
	private Long rrNumber;
	
	@JsonProperty("DtV") 
	@Builder.Default
	private String dtV="";
	@JsonProperty("TimeV") 
	@Builder.Default
	private String timeV=""; 
	@JsonProperty("InoutV")
	@Builder.Default
	private String inoutV=""; 
	@JsonProperty("StatV")
	@Builder.Default
	private String statV=""; 
	@JsonProperty("Opt") 
	@Builder.Default
	private String opt="T";
	
	
}
