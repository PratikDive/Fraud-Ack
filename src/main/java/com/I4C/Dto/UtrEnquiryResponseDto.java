package com.I4C.Dto;

import lombok.Data;

@Data
public class UtrEnquiryResponseDto {
	 private String status;
	    private String message;
	    private UtrSuccessResDto response;
	    private int error;
}
