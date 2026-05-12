package com.I4C.exception;

import java.util.ArrayList;
import java.util.List;

import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.IncidentDetailsDto;

public class InvalidRrnException extends RuntimeException implements ApiException {


	private  String errorCode;
	 private  List<IncidentDetailsDto> invalidRrn = new ArrayList<IncidentDetailsDto>();;
	AcknowlegementCoreDetailsDto pendingdetails = new AcknowlegementCoreDetailsDto();
	public InvalidRrnException(String errorCode, String description,List<IncidentDetailsDto> invalidRrn,AcknowlegementCoreDetailsDto PendingRequest) {
		super(description);
		this.errorCode =errorCode;
		this.invalidRrn=invalidRrn;
		this.pendingdetails=PendingRequest;
	}
	public String getErrorCode() {
		return errorCode;
	}
	public List<IncidentDetailsDto> getInvalidRrn() {
		return new ArrayList<IncidentDetailsDto>(invalidRrn);
	}
	public void setPendingdetails(AcknowlegementCoreDetailsDto pendingdetails) {
		this.pendingdetails = pendingdetails;
	}
	public AcknowlegementCoreDetailsDto getPendingdetails() {
		return pendingdetails;
	}
	
	
}
