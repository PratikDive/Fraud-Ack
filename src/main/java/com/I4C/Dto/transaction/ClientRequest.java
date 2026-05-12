package com.I4C.Dto.transaction;

import java.util.List;

import lombok.Data;




@Data
public class ClientRequest<T> {
	private String acknowledgementNo;

	private String jobId;

	private List<T> transactions;
}
