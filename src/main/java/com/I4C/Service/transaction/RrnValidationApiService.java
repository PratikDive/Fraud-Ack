package com.I4C.Service.transaction;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.I4C.Dao.AcknowledgmentCoreDetailsDao1;
import com.I4C.Dao.IncidentDetailsDao;
import com.I4C.Repository.CbsRepository;
import com.I4C.Service.OrchestrationService;
import com.I4C.utils.RrnStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dto.AccountValidationApiResponse;
import com.I4C.Dto.AccountValidationResDto;
import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.ApiValidationErrorResDto;
import com.I4C.Dto.BankTransaction;
import com.I4C.Dto.I4CErrorRequest;
import com.I4C.Dto.IncidentDetailsDto;
import com.I4C.Dto.RrnSuccessResponseTransactionDto;
import com.I4C.Dto.RrnValidationRequestDto;
import com.I4C.Dto.RrnValidationResponseDto;
import com.I4C.Service.I4CErrorRequestProcessor;
import com.I4C.exception.InvalidRrnException;
import com.I4C.utils.I4CErroRequestMapping;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j

public class RrnValidationApiService {
	private final WebClient webClient;
	private final I4CErrorRequestProcessor I4CErrorRequestProcessor;
	private final I4CErroRequestMapping i4cErroRequestMapping;
	private final BankTransactionDao bankTransactionDao;
	private final IncidentDetailsDao incidentDetailsDao;
	private final CbsRepository cbsRepository;
	private final AcknowledgmentCoreDetailsDao1 acknowledgmentCoreDetailsDao;

	@Value("${api.rrn.validation.url}")
	String url;
	@Value("${sponsor.bank.rrnValidation}")
	String bankName;
	

//	public List<IncidentDetailsDto> validateRrn(AcknowlegementCoreDetailsDto PendingRequest,int bankcode) {
//		String rrnValidationURL = url + bankName;
//		List<IncidentDetailsDto> validRrNumber = new ArrayList<>();
//		List<IncidentDetailsDto> invalidRrNumber = new ArrayList<IncidentDetailsDto>();
////		List<IncidentDetailsDto> listOfIncidentDetails = PendingRequest.getIncidents();
//
//	//	String regex = "^[0-9]$";
//
//		List<IncidentDetailsDto> listOfIncidentDetails = PendingRequest.getIncidents().stream()
//				.filter(incindents ->  { String rrn = incindents.getRrn();
//	            if (rrn != null && rrn.length() == 12) {
//	                if (rrn.matches("\\d{12}")) {
//	                    // valid: only digits, length 12
//	                    return true;
//	                } else {
//	                    // invalid: length 12 but not purely numeric
//	                    invalidRrNumber.add(incindents);
//	                }
//	            }
//	            return false;})
//				.toList();
//
//		ObjectMapper mapper = new ObjectMapper();
//
//		for (IncidentDetailsDto rrn : listOfIncidentDetails) {
//
//
//			long rrNumber = Long.parseLong(rrn.getRrn());
//			RrnValidationRequestDto rrnValidationRequestDto = MapToDto(rrNumber);
//			log.info("Request for each RRN : {}", rrnValidationRequestDto.toString());
//			ResponseEntity<RrnValidationResponseDto<JsonNode>> responseEntity = webClient.post().uri(rrnValidationURL)
//					.header("Authorization", "Bearer " + TokenApiService.token).bodyValue(rrnValidationRequestDto)
//					.retrieve().toEntity(new ParameterizedTypeReference<RrnValidationResponseDto<JsonNode>>() {
//					}).block();
//
//
//
//			try {
//				if (responseEntity != null && responseEntity.getStatusCode().is2xxSuccessful()) {
//					RrnValidationResponseDto<JsonNode> rrnValidationResponseDto = responseEntity.getBody();
//
//					if ("SUCCESS".equals(rrnValidationResponseDto.getStatus())) {
//						RrnSuccessResponseTransactionDto success = mapper.treeToValue(rrnValidationResponseDto.getResponse(),
//								RrnSuccessResponseTransactionDto.class);
//						RrnValidationResponseDto<RrnSuccessResponseTransactionDto> successResponse = new RrnValidationResponseDto<>();
//								successResponse.setStatus(rrnValidationResponseDto.getStatus());
//						successResponse.setMessage(rrnValidationResponseDto.getStatus());
//						successResponse.setResponse(success);
//							validRrNumber.add(rrn);
//
//						log.info("Valid RRN list successResponse : {}",successResponse);
//
//					}else if ("Enquiry Couldn't be successfully".equals(rrnValidationResponseDto.getMessage()) ||"FAIL".equalsIgnoreCase(rrnValidationResponseDto.getStatus())) {
//						ApiValidationErrorResDto failure = mapper.treeToValue(rrnValidationResponseDto.getResponse(),
//								ApiValidationErrorResDto.class);
//						RrnValidationResponseDto<ApiValidationErrorResDto> failureResponse = new RrnValidationResponseDto<>();
//						failureResponse.setStatus(rrnValidationResponseDto.getStatus());
//						failureResponse.setMessage(rrnValidationResponseDto.getMessage());
//						failureResponse.setResponse(failure);
//						invalidRrNumber.add(rrn);
//
//						log.info("Invalid RRN list failureResponse : {}",failureResponse);
//
//					}
//				}
//
//
//			} catch (JsonProcessingException | IllegalArgumentException e) {
//
//				log.error("exception occurred while Mapping Account validation {}", e.getMessage());
//				}
//
//
//		}
//
//		//Update validity flag to valid for valid RRNs
//		if (!validRrNumber.isEmpty()) {
//			incidentDetailsDao.updateRRNValidityStatus(validRrNumber, bankcode, RrnStatus.VALID.getCode());
//		}
//		try {
//			if (!invalidRrNumber.isEmpty()) {
//				incidentDetailsDao.updateRRNValidityStatus(invalidRrNumber,bankcode, RrnStatus.INVALID.getCode());
//				throw new InvalidRrnException("50006", "RRN/Reference Number Mismatch", invalidRrNumber,
//						PendingRequest);
//
//
//			}
//
//		} catch (InvalidRrnException ex) {
//
//	List<BankTransaction> mapToDtoForRrnValidation = i4cErroRequestMapping.mapToDtoForRrnValidation(ex, invalidRrNumber,PendingRequest);
//	bankTransactionDao.insertExceptionTransaction(mapToDtoForRrnValidation, PendingRequest.getPayerBankCode());
//
//
//		}
//
//		return validRrNumber;
//	}


public List<IncidentDetailsDto> validateRrn(AcknowlegementCoreDetailsDto PendingRequest, int bankcode) {

	List<IncidentDetailsDto> validRrNumber = new ArrayList<>();
	List<IncidentDetailsDto> invalidRrNumber = new ArrayList<>();

	List<IncidentDetailsDto> listOfIncidentDetails = PendingRequest.getIncidents().stream()
				.filter(incindents ->  { String rrn = incindents.getRrn();
	            if (rrn != null && rrn.length() == 12) {
	                if (rrn.matches("\\d{12}")) {
	                    // valid: only digits, length 12
	                    return true;
	                } else {
	                    // invalid: length 12 but not purely numeric
	                    invalidRrNumber.add(incindents);
	                }
	            }
	            return false;})
				.toList();


	for (IncidentDetailsDto rrn : listOfIncidentDetails) {

		try {
			log.info("RRN validating before query " + rrn.getRrn());
			boolean isValid = cbsRepository.validateRrn(rrn.getRrn());
			log.info("RRN validating " + rrn.getRrn());
			if (isValid) {
				validRrNumber.add(rrn);
				log.info("Valid RRN: {}", rrn.getRrn());
			} else {
				invalidRrNumber.add(rrn);
				log.info("Invalid RRN: {}", rrn.getRrn());
			}
		} catch (Exception e) {
			log.error("CBS DB error while validating RRN: {} — {}",
					rrn.getRrn(), e.getMessage());
			invalidRrNumber.add(rrn);
		}
	}

	if (!validRrNumber.isEmpty()) {
		incidentDetailsDao.updateRRNValidityStatus(validRrNumber, bankcode, RrnStatus.VALID.getCode());
	}

	try {
		if (!invalidRrNumber.isEmpty()) {
			incidentDetailsDao.updateRRNValidityStatus(invalidRrNumber, bankcode, RrnStatus.INVALID.getCode());
			throw new InvalidRrnException("50006", "RRN/Reference Number Mismatch",
					invalidRrNumber, PendingRequest);
		}
	} catch (InvalidRrnException ex) {
		List<BankTransaction> mapToDtoForRrnValidation =
				i4cErroRequestMapping.mapToDtoForRrnValidation(ex, invalidRrNumber, PendingRequest);
		bankTransactionDao.insertExceptionTransaction(
				mapToDtoForRrnValidation, PendingRequest.getPayerBankCode());
		acknowledgmentCoreDetailsDao.updateResponseFlagToPending(PendingRequest.getAcknowledgementNo(),PendingRequest.getPayerBankCode(), PendingRequest.getPayerAccountNumber());


	}

	return validRrNumber;
}


	private RrnValidationRequestDto MapToDto(long rrNumber) {
		return RrnValidationRequestDto.builder().rrNumber(rrNumber).opt("T").build();
	}

}
