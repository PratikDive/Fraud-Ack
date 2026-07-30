package com.I4C.Service.transaction;

import java.util.List;

import com.I4C.Dao.AcknowledgmentCoreDetailsDao1;
import com.I4C.Dto.*;
import com.I4C.Service.BankConfigService;
import com.I4C.Service.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Service.I4CErrorRequestProcessor;
import com.I4C.exception.AccountNotFoundException;
import com.I4C.exception.ServerDownException;
import com.I4C.utils.I4CErroRequestMapping;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountValidationApiService {
	private final WebClient webClient;
	private final I4CErrorRequestProcessor I4CErrorRequestProcessor;
	private final I4CErroRequestMapping i4cErroRequestMapping;
	private final BankTransactionDao bankTransactionDao;
	private final AcknowledgmentCoreDetailsDao1 acknowledgmentCoreDetailsDao;
	private final BranchCode branchCode1;
	@Value("${api.account.validation.url}")
	String url;
	@Value("${sponsor.bank.accountValidation}")
	String bankName;
	private final TokenService tokenService;

	private final BankConfigService configService;
	private final BankCode bankCode;

	public AccountValidationApiResponse<?> validateAccountNumber(AcknowlegementCoreDetailsDto PendingRequest,
			BankDetailsDto bankDetailsDto) {
		String AccountValidationURL = url + bankName;
		AccountValidationReqDto accountValidationReqDto = new AccountValidationReqDto(PendingRequest.getPayerAccountNumber());

		AccountValidationApiResponse<?> response = accountValidate(AccountValidationURL, accountValidationReqDto,
				PendingRequest);

		if (response != null) {

			try {
				if (response.getError() == 1) {
					log.info("Error Code:-{}",response.getError());
					ApiValidationErrorResDto errorResponse = (ApiValidationErrorResDto) response.getResponse();
					if ("INVALID ACCOUNT NUMBER".equals(errorResponse.getErrorMessage()) || "INVALID CHECK DIGIT".equals(errorResponse.getErrorMessage()))  {
						log.error("Account not found exception occured {} for ", PendingRequest.getPayerAccountNumber());
						throw new AccountNotFoundException("40002", "Account Not Found");
					} else {

						throw new ServerDownException("60002", "SERVICE UNAVAILABLE");

					}
				} else {
					log.info("-------Account validation response {}------------", response);

				}

			} catch (AccountNotFoundException ex) {
				log.error("-------account not found Exception occured for Acc no:-{}",PendingRequest.getPayerAccountNumber() + ex.getMessage());

				List<BankTransaction> ExceptionRecords = i4cErroRequestMapping.mapToDtoForInvalidAccountNo(ex,
						PendingRequest);
				bankTransactionDao.insertExceptionTransaction(ExceptionRecords, PendingRequest.getPayerBankCode());
				//Updating the response_flag to P
				acknowledgmentCoreDetailsDao.updateResponseFlagToPending(PendingRequest.getAcknowledgementNo(),PendingRequest.getPayerBankCode(), PendingRequest.getPayerAccountNumber());



				return null;
			} catch (ServerDownException ex) {
				log.info("-------Server Down Exception occurred for Acc no:-{}",PendingRequest.getPayerAccountNumber(), ex);

				List<BankTransaction> ExceptionRecords = i4cErroRequestMapping.mapToDtoForInvalidAccountNo(ex,
						PendingRequest);
				bankTransactionDao.insertExceptionTransaction(ExceptionRecords, PendingRequest.getPayerBankCode());

				return null;
			} catch (Exception ex) {
				log.info("------- Exception occurred for Acc no:-{}",PendingRequest.getPayerAccountNumber(), ex);
				List<BankTransaction> ExceptionRecords = i4cErroRequestMapping.mapToDtoForInvalidAccountNo(ex,
						PendingRequest);
				bankTransactionDao.insertExceptionTransaction(ExceptionRecords, PendingRequest.getPayerBankCode());

				return null;
			}
		}

		return response;
	}

	private AccountValidationApiResponse<?> accountValidate(String fullUrl,
			AccountValidationReqDto accountValidationReqDto, AcknowlegementCoreDetailsDto PendingRequest) {
		ObjectMapper mapper = new ObjectMapper();
		try {

			ResponseEntity<AccountValidationApiResponse<JsonNode>> responseEntity = callExternalApiForAccountValidation(
					fullUrl, accountValidationReqDto, PendingRequest);


			if (responseEntity != null && responseEntity.getStatusCode().is2xxSuccessful()) {
				AccountValidationApiResponse<JsonNode> rawResponse = responseEntity.getBody();
				try {
					if ("SUCCESS".equals(rawResponse.getStatus())) {

						log.info("Account number validate sucessfully  {}", PendingRequest.getPayerAccountNumber());
						AccountValidationResDto success = mapper.treeToValue(rawResponse.getResponse(),
								AccountValidationResDto.class);
						AccountValidationApiResponse<AccountValidationResDto> successResponse = new AccountValidationApiResponse<>();
						successResponse.setStatus(rawResponse.getStatus());
						successResponse.setMessage(rawResponse.getMessage());
						successResponse.setError(rawResponse.getError());
						successResponse.setResponse(success);

						String branchCode = String.format("%05d", success.getDefInt101());
						branchCode1.setBranchCode(branchCode);

						return successResponse;

					} else {
						ApiValidationErrorResDto error = mapper.treeToValue(rawResponse.getResponse(),
								ApiValidationErrorResDto.class);
						AccountValidationApiResponse<ApiValidationErrorResDto> errorResponse = new AccountValidationApiResponse<>();
						errorResponse.setStatus(rawResponse.getStatus());
						errorResponse.setMessage(rawResponse.getMessage());
						errorResponse.setError(rawResponse.getError());
						errorResponse.setResponse(error);
						return errorResponse;
					}
				} catch (JsonProcessingException | IllegalArgumentException e) {

					log.error("exception occurred while Mapping Account validation ", e);
				}
			}

		} catch (ServerDownException e) {
			List<BankTransaction> ExceptionRecords = i4cErroRequestMapping.mapToDtoForInvalidAccountNo(e,
					PendingRequest);
			bankTransactionDao.insertExceptionTransaction(ExceptionRecords, PendingRequest.getPayerBankCode());
			return null;
		}
		return null;
	}

	private ResponseEntity<AccountValidationApiResponse<JsonNode>> callExternalApiForAccountValidation(String fullUrl,
			AccountValidationReqDto accountValidationReqDto, AcknowlegementCoreDetailsDto PendingRequest) {
		ResponseEntity<AccountValidationApiResponse<JsonNode>> responseEntity = null;

		log.info("Request for account validation dto: {}",accountValidationReqDto.toString());

		fullUrl =configService.getByBankCode(bankCode.getCode()).getAccountValidationUrl();

		log.info("Account Validation URL: " + fullUrl);

		String token = tokenService.getToken(TokenApiService.token);
		log.info("Token for Account Validation: {} ", token);

		try {
			responseEntity = webClient.post().uri(fullUrl).header("Authorization", "Bearer " + token)
					.bodyValue(accountValidationReqDto).retrieve()
					.toEntity(new ParameterizedTypeReference<AccountValidationApiResponse<JsonNode>>() {
					}).block();

			log.info("Account Validation Response : {}", responseEntity);


		} catch (ServerDownException ex) {
			List<BankTransaction> ExceptionRecords = i4cErroRequestMapping.mapToDtoForInvalidAccountNo(ex,
					PendingRequest);
			bankTransactionDao.insertExceptionTransaction(ExceptionRecords, PendingRequest.getPayerBankCode());
			return null;

		}

		return responseEntity;

	}
}

/*




 */

