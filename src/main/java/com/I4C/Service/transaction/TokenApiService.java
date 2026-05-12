package com.I4C.Service.transaction;

import java.time.Duration;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.BankTransaction;
import com.I4C.Dto.TokenResponseDto;
import com.I4C.exception.ServerDownException;
import com.I4C.utils.I4CErroRequestMapping;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenApiService {
	@Value("${api.token.url}")
	String tokenUrl;

	private final WebClient webClient;
	private final I4CErroRequestMapping i4cErroRequestMapping;
	private final BankTransactionDao bankTransactionDao;
	public static String token = null;

	public String generateToken(String bankName, AcknowlegementCoreDetailsDto PendingRequest) {
		String fullUrl = tokenUrl + bankName;
		TokenResponseDto tokenResponse = null;

		try {

			tokenResponse = webClient.get().uri(fullUrl).retrieve().bodyToMono(TokenResponseDto.class).block();

			log.info("Token Response : {}", tokenResponse);
//			if ("SUCCESS".equals(tokenResponse.getStatus())) {
//				return tokenResponse.getResponse();
//
//			}
		} catch (ServerDownException ex) {
			List<BankTransaction> ExceptionRecords = i4cErroRequestMapping.mapToDtoForInvalidAccountNo(ex,
					PendingRequest);
			bankTransactionDao.insertExceptionTransaction(ExceptionRecords, PendingRequest.getPayerBankCode());
			return null;
		}

		System.out.println(tokenResponse);
		token = tokenResponse.getResponse();
		return token;

	}

}