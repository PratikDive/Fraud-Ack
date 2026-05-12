package com.I4C.Service.transaction;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.I4C.Dao.IncidentDetailsDao;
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

	@Value("${api.rrn.validation.url}")
	String url;
	@Value("${sponsor.bank.rrnValidation}")
	String bankName;
	

	public List<IncidentDetailsDto> validateRrn(AcknowlegementCoreDetailsDto PendingRequest,int bankcode) {
		String rrnValidationURL = url + bankName;
		List<IncidentDetailsDto> validRrNumber = new ArrayList<>();
		List<IncidentDetailsDto> invalidRrNumber = new ArrayList<IncidentDetailsDto>();
//		List<IncidentDetailsDto> listOfIncidentDetails = PendingRequest.getIncidents();

		List<IncidentDetailsDto> listOfIncidentDetails = PendingRequest.getIncidents().stream()
				.filter(incindents -> incindents.getRrn() != null && incindents.getRrn().length() == 12
						)
				.toList();

		ObjectMapper mapper = new ObjectMapper();

		for (IncidentDetailsDto rrn : listOfIncidentDetails) {
			long rrNumber = Long.parseLong(rrn.getRrn());
			RrnValidationRequestDto rrnValidationRequestDto = MapToDto(rrNumber);
			log.info("Request for each RRN : {}", rrnValidationRequestDto.toString());
			ResponseEntity<RrnValidationResponseDto<JsonNode>> responseEntity = webClient.post().uri(rrnValidationURL)
					.header("Authorization", "Bearer " + TokenApiService.token).bodyValue(rrnValidationRequestDto)
					.retrieve().toEntity(new ParameterizedTypeReference<RrnValidationResponseDto<JsonNode>>() {
					}).block();


			
			try {
				if (responseEntity != null && responseEntity.getStatusCode().is2xxSuccessful()) {
					RrnValidationResponseDto<JsonNode> rrnValidationResponseDto = responseEntity.getBody();

					if ("SUCCESS".equals(rrnValidationResponseDto.getStatus())) {
						RrnSuccessResponseTransactionDto success = mapper.treeToValue(rrnValidationResponseDto.getResponse(),
								RrnSuccessResponseTransactionDto.class);
						RrnValidationResponseDto<RrnSuccessResponseTransactionDto> successResponse = new RrnValidationResponseDto<>();
								successResponse.setStatus(rrnValidationResponseDto.getStatus());
						successResponse.setMessage(rrnValidationResponseDto.getStatus());
						successResponse.setResponse(success);
							validRrNumber.add(rrn);

						log.info("Valid RRN list successResponse : {}",successResponse);

					}else if ("Enquiry Couldn't be successfully".equals(rrnValidationResponseDto.getMessage())) {
						ApiValidationErrorResDto failure = mapper.treeToValue(rrnValidationResponseDto.getResponse(),
								ApiValidationErrorResDto.class);
						RrnValidationResponseDto<ApiValidationErrorResDto> failureResponse = new RrnValidationResponseDto<>();
						failureResponse.setStatus(rrnValidationResponseDto.getStatus());
						failureResponse.setMessage(rrnValidationResponseDto.getMessage());
						failureResponse.setResponse(failure);
						invalidRrNumber.add(rrn);

						log.info("Invalid RRN list failureResponse : {}",failureResponse);
						 
					}
				}
				else {
					
				}
				
			
			} catch (JsonProcessingException | IllegalArgumentException e) {

				log.error("exception occurred while Mapping Account validation {}", e.getMessage());
				}

		
		}
		try {
			if (!invalidRrNumber.isEmpty()) {
				incidentDetailsDao.updateRRNValidityStatus(invalidRrNumber,bankcode, RrnStatus.INVALID.getCode());
				throw new InvalidRrnException("50006", "RRN/Reference Number Mismatch", invalidRrNumber,
						PendingRequest);


			}

		} catch (InvalidRrnException ex) {
			
	List<BankTransaction> mapToDtoForRrnValidation = i4cErroRequestMapping.mapToDtoForRrnValidation(ex, PendingRequest);
	bankTransactionDao.insertExceptionTransaction(mapToDtoForRrnValidation, PendingRequest.getPayerBankCode());
    

		}

		return validRrNumber;
	}

	private RrnValidationRequestDto MapToDto(long rrNumber) {
		return RrnValidationRequestDto.builder().rrNumber(rrNumber).opt("T").build();
	}

}
