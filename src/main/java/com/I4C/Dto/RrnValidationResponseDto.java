package com.I4C.Dto;




import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RrnValidationResponseDto<T> {
@JsonProperty("status")
	private String status;
@JsonProperty("message")
	private String message;
@JsonProperty("response")
	private T response;
@JsonProperty("error")
	private int error;

}



