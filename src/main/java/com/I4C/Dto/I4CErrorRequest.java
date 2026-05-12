package com.I4C.Dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class I4CErrorRequest {
	
	
	private String acknowledgement_no  ;
	private String job_id;
	
	
	private List<ErrorTransactionDTO> transactions;
}
