package com.I4C.Service.transaction;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.BalanceEnquiryApiResponseDto;
import com.I4C.Dto.BalanceEnquiryRequestDto;
import com.I4C.Dto.BankTransaction;
import com.I4C.exception.ServerDownException;
import com.I4C.utils.I4CErroRequestMapping;

import lombok.RequiredArgsConstructor;
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceEnquiryApiService {

	// private final RestTemplate restTemplate;

	private final WebClient webClient;
	private final I4CErroRequestMapping i4cErroRequestMapping;
	private final BankTransactionDao bankTransactionDao;

	@Value("${api.balance.url}")
	String balanceUrl;

	public BalanceEnquiryApiResponseDto fetchBalance2(HttpMethod method, BalanceEnquiryRequestDto requestBody,
			 String bankName,AcknowlegementCoreDetailsDto PendingRequest) {
		String fullUrl = balanceUrl + bankName;
		BalanceEnquiryApiResponseDto shortEnquiryData=null;

		log.info("Request for balance API : {}", requestBody.toString());

		try {
		 shortEnquiryData = webClient.post().uri(fullUrl)
				.header("Authorization", "Bearer " + TokenApiService.token).bodyValue(requestBody).retrieve()
				.bodyToMono(BalanceEnquiryApiResponseDto.class).block();

		 log.info("Balance data API response : {}", shortEnquiryData);

		} catch (ServerDownException ex) {
			List<BankTransaction> ExceptionRecords = i4cErroRequestMapping.mapToDtoForInvalidAccountNo(ex,
					PendingRequest);
			bankTransactionDao.insertExceptionTransaction(ExceptionRecords, PendingRequest.getPayerBankCode());
			return null;
		}
			
		return shortEnquiryData;
	}

}
