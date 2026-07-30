package com.I4C.Service.transaction;

import java.util.ArrayList;
import java.util.List;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dao.IncidentDetailsDao;
import com.I4C.Dto.*;
import com.I4C.Service.BankConfigService;
import com.I4C.Service.TokenService;
import com.I4C.exception.InvalidRrnException;
import com.I4C.utils.I4CErroRequestMapping;
import com.I4C.utils.RrnStatus;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtrEnquiryApiService {

	private final WebClient webClient;
	private final ModelMapper modelMapper;
	private final I4CErroRequestMapping i4cErroRequestMapping;
	private final BankTransactionDao bankTransactionDao;
	private final IncidentDetailsDao incidentDetailsDao;
	private final BankCode bankCode;
	private final BankConfigService bankConfigService;
	private final TokenService tokenService;

	UtrEnquiryResponseDto utrEnquiryResponseDto = new UtrEnquiryResponseDto();
	ObjectMapper obj = new ObjectMapper();

	public List<IncidentDetailsDto>  validateUtr(AcknowlegementCoreDetailsDto PendingRequest) {
		List<IncidentDetailsDto> validUtr = new ArrayList<>();
		List<IncidentDetailsDto> invalidUtr = new ArrayList<>();

		String token = tokenService.getToken(TokenApiService.token);
		String regex = "^[a-zA-Z0-9]{16,22}$";
		String   utr = null;

     List<IncidentDetailsDto> listOfUtr = PendingRequest.getIncidents().stream()
        .filter(incident -> {
            String rrn = incident.getRrn();
            return rrn != null && rrn.matches(regex);
        })
        .toList();

		for (IncidentDetailsDto incidentDetailsDto : listOfUtr) {
			UtrEnquiryRequestDto maptoUtrEnquiryDto = maptoUtrEnquiryDto(incidentDetailsDto);
			try {
				String json = obj.writeValueAsString(maptoUtrEnquiryDto);
				log.info("JSON  " + json);
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			String url = bankConfigService.getByBankCode(bankCode.getCode()).getUtrUrl();
			utrEnquiryResponseDto = webClient.post().uri(url).header("Authorization", "Bearer " + token)
					.bodyValue(maptoUtrEnquiryDto).retrieve().bodyToMono(UtrEnquiryResponseDto.class).block();

			if ("SUCCESS".equals(utrEnquiryResponseDto.getStatus())) {
				validUtr.add(incidentDetailsDto);
			} else {
				invalidUtr.add(incidentDetailsDto);
			}

		}

        log.info("List of valid UTR : {}", validUtr);
        log.info("List of Invalid UTR : {}", invalidUtr);

		if (!validUtr.isEmpty()) {
			incidentDetailsDao.updateRRNValidityStatus(validUtr, bankCode.getCode(), RrnStatus.VALID.getCode());
		}
		try {

			if (!invalidUtr.isEmpty()) {
				throw new InvalidRrnException("50006", "RRN/Reference Number Mismatch", invalidUtr,
						PendingRequest);
			}

		}catch (InvalidRrnException e){
			List<BankTransaction> mapToDtoForRrnValidation = i4cErroRequestMapping.mapToDtoForRrnValidation(e, invalidUtr, PendingRequest);
			bankTransactionDao.insertExceptionTransaction(mapToDtoForRrnValidation, PendingRequest.getPayerBankCode());
			incidentDetailsDao.updateRRNValidityStatus(invalidUtr, bankCode.getCode(), RrnStatus.INVALID.getCode());
		}

		return validUtr;
	}

	public UtrEnquiryRequestDto maptoUtrEnquiryDto(IncidentDetailsDto incidentDetailsDto) {
		UtrEnquiryRequestDto utrEnquiryRequestDto = UtrEnquiryRequestDto.builder().dfltInt1(0)
				.dfltStr1(incidentDetailsDto.getRrn()).amt1("").dfltStr2("").dfltStr21("").dfltStr22("").dt1("00000000")
				.dfltStr23("ALL").dfltStr24("00000").dfltStr25(incidentDetailsDto.getRrn()).dfltStr26("S000")
				.dfltInt11(0).ltstKey("").build();
		return utrEnquiryRequestDto;

	}

}
