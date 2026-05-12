package com.I4C.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class I4CResponseDto {
	
	private String data;
	private String message;
	private String status;

}
