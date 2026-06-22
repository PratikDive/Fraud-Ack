package com.I4C.utils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.BankTransaction;
import com.I4C.Dto.ErrorDetailDto;
import com.I4C.Dto.I4CErrorRequest;
import com.I4C.Dto.IncidentDetailsDto;
import com.I4C.exception.ApiException;
import com.I4C.exception.InvalidRrnException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;


@Component
@Slf4j
public class I4CErroRequestMapping {
	private static final ObjectMapper obj = new ObjectMapper();
//	public static I4CErrorRequest mapToDto(Exception exception,AcknowlegementCoreDetailsDto PendingRequest) {
//	
//	ApiException ex = (ApiException) exception;
//		String errorCode = ex.getErrorCode();
//		ErrorTransactionDto errorTansactionDto = ErrorTransactionDto.builder().rootRrnTransactionId("").rootBankId(0)
//				.rootAccountNumber("").amount(0).transactionDatetime("").disputedAmount("").remarks(ex.getMessage())
//				.statusCode(errorCode).build();
//		List<ErrorTransactionDto> errorTansactionList = Arrays.asList(errorTansactionDto);
//		I4CErrorRequest errorRequest = I4CErrorRequest.builder().acknowledgement_no("").job_id("")
//				.transactions(errorTansactionList).build();
//
//		try {
//			String writeValueAsString = obj.writeValueAsString(errorRequest);
//			System.out.println(writeValueAsString);
//		} catch (JsonProcessingException e) {
//			e.printStackTrace();
//		}
//		return errorRequest;
//
//	}
//
//	public static I4CErrorRequest mapToDtoForInvalidRrn(Throwable root) {
//		ObjectMapper obj = new ObjectMapper();
//		InvalidRrnException ex = (InvalidRrnException) root;
//		String errorCode = Integer.toString(ex.getErrorCode());
//	 List<IncidentDetailsDto> invalidRrnList = ex.getInvalidRrn();
//		List<ErrorTransactionDto> errorTansactionList = new ArrayList<ErrorTransactionDto>();
//AcknowlegementCoreDetailsDto pendingdetails = ex.getPendingdetails();
//		for (IncidentDetailsDto incidentDto : invalidRrnList) {
//			ErrorTransactionDto errorTansactionDto = ErrorTransactionDto.builder().rootRrnTransactionId(incidentDto.getRrn())
//					.rootBankId(String.valueOf(pendingdetails.getPayerBankCode())).rootAccountNumber(pendingdetails.getPayerAccountNumber()).amount("").transactionDatetime("").disputedAmount("")
//					.amount(String.valueOf(incidentDto.getAmount())).transactionDatetime(incidentDto.getTransactionTime()).remarks(ex.getMessage()).statusCode(errorCode).build();
//			errorTansactionList.add(errorTansactionDto);
//
//		}
//
//		I4CErrorRequest errorRequest = I4CErrorRequest.builder().acknowledgement_no(pendingdetails.getAcknowledgementNo()).job_id("")
//				.transactions(errorTansactionList).build();
//
//		try {
//			String writeValueAsString = obj.writeValueAsString(errorRequest);
//			System.out.println(writeValueAsString);
//		} catch (JsonProcessingException e) {
//			e.printStackTrace();
//		}
//		return errorRequest;
//
//	}
	
	
	
	public List<BankTransaction>  mapToDtoForInvalidAccountNo(Exception exception,AcknowlegementCoreDetailsDto PendingRequest) {
		
		
		//insert logs here 
	ApiException ex = (ApiException) exception;
		
		List<IncidentDetailsDto> incidents = PendingRequest.getIncidents();
		List<BankTransaction> bankTransactionRecords = new ArrayList<>();
		
	
		for(IncidentDetailsDto incidentRecord: incidents) {
			BankTransaction bankTransactionDto = new BankTransaction();
			bankTransactionDto.setAcknowledgementNo(PendingRequest.getAcknowledgementNo());
			bankTransactionDto.setJobId(PendingRequest.getJobId());
			bankTransactionDto.setRootAccountNumber(PendingRequest.getPayerAccountNumber());
			bankTransactionDto.setRootRrnTransactionId(incidentRecord.getRrn());
			bankTransactionDto.setRootBankId(PendingRequest.getPayerBankCode());
			bankTransactionDto.setAmount(BigDecimal.valueOf(incidentRecord.getAmount()));
			bankTransactionDto.setTransactionDatetime(incidentRecord.getTransactionDatetime());
			bankTransactionDto.setDisputedAmount(BigDecimal.valueOf(incidentRecord.getDisputedAmount()));
			bankTransactionDto.setRemarks(ex.getMessage());
			bankTransactionDto.setStatusCode(ex.getErrorCode());
			bankTransactionRecords.add(bankTransactionDto);

		}
		


		return bankTransactionRecords;

	}
	
	
	public List<BankTransaction>  mapToDtoForRrnValidation(Exception exception,List<IncidentDetailsDto> invalidUtr,AcknowlegementCoreDetailsDto PendingRequest ) {
		
	ApiException ex = (ApiException) exception;
		
		//List<IncidentDetailsDto> incidents = PendingRequest.getIncidents();
		List<BankTransaction> bankTransactionRecords = new ArrayList<>();
		
	
		for(IncidentDetailsDto incidentRecord: invalidUtr) {
			BankTransaction bankTransactionDto = new BankTransaction();
			bankTransactionDto.setAcknowledgementNo(PendingRequest.getAcknowledgementNo());
			bankTransactionDto.setJobId(PendingRequest.getJobId());
			bankTransactionDto.setRootRrnTransactionId(incidentRecord.getRrn());
			bankTransactionDto.setRootBankId(PendingRequest.getPayerBankCode());
			bankTransactionDto.setAmount(BigDecimal.valueOf(incidentRecord.getAmount()));
			bankTransactionDto.setTransactionDatetime(incidentRecord.getTransactionDatetime());
			bankTransactionDto.setDisputedAmount(BigDecimal.valueOf(incidentRecord.getDisputedAmount()));
			bankTransactionDto.setRemarks(ex.getMessage());
			bankTransactionDto.setStatusCode(ex.getErrorCode());
			bankTransactionDto.setRootAccountNumber(PendingRequest.getPayerAccountNumber());
			bankTransactionRecords.add(bankTransactionDto);

		}
		
		


		return bankTransactionRecords;

	}
	
	

}
