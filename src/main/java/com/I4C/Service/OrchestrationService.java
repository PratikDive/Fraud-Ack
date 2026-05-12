package com.I4C.Service;

import java.util.ArrayList;
import java.util.List;

import com.I4C.Dto.*;
import com.I4C.utils.ProcessStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.I4C.Dao.AcknowledgmentCoreDetailsDao1;
import com.I4C.Dao.BankDetailDao;
import com.I4C.Service.transaction.TokenApiService;
import com.I4C.exception.SafeExecutor;
import com.I4C.exception.ServerDownException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrchestrationService {
	private final AccountValidationService accountValidationService;
	private final RrnValidationService rrnValidationService;
	private final BalanceEnquiryService balanceEnquiryService;
	private final TransactionService transactionService;
	private final TokenApiService tokenApiService;
	private final AcknowledgmentCoreDetailsDao1 acknowledgementCoreDetailsDao;
	private final TokenService tokenService;
	private final Layer0TransactionService layer0TransactionService;
	private final BankDetailDao bankDetailDao;
	private final ApiFailureProcessor failureProcessor;
	private final UtrEnquiryService utrEnquiryService;
	private final BankCode bankCode;

	@Value("${sponsor.bank.accountValidation}")
	private String bankName;



	public void executeTask() throws Exception {
		{

			List<BankDetailsDto> fetchActiveBankDetails = bankDetailDao.getBankDetails();

			for (BankDetailsDto bankDetailsDto : fetchActiveBankDetails) {
				log.info("-----------------processing bank:-{} and bankcode:-{}------------------",bankDetailsDto.getBankName(), bankDetailsDto.getBankCode());
				bankCode.setCode(bankDetailsDto.getBankCode());
				//need to change here to fetch data based on UNPROCESSED
				List<AcknowlegementCoreDetailsDto> pendingRequests = acknowledgementCoreDetailsDao
						.FetchPendingAcknowlegement(bankCode.getCode());

				if (pendingRequests.isEmpty()) {
					log.info("--------------NO PENDING REQUEST TO PROCESS!-------------------");
					return;
				}

				for (AcknowlegementCoreDetailsDto request : pendingRequests) {
					log.info("-----------------ACK NO:-{}------------------", request.getAcknowledgementNo());

//					if (!"N".equals(request.getHoldFlag()) && !"N".equals(request.getStatementFlag())) {
//						// Both flags are already processed → skip this acknowledgement
//						continue;
//					}
					if (ProcessStatus.PROCESSED.getCode().equals(request.getHoldFlag())
							&& ProcessStatus.PROCESSED.getCode().equals(request.getStatementFlag())) {
						// Both flags are already processed → skip this acknowledgement
						continue;
					}

					String token = tokenApiService.generateToken(bankName, request);
					if (token == null) {
						log.warn("-------token is null---------");
						continue;
					}
					// throw new IllegalStateException("Token generation failed");
					AccountValidationApiResponse<?> accountValidate = accountValidationService.accountValidate(request,
							bankDetailsDto);
					if (accountValidate == null || !"SUCCESS".equals(accountValidate.getStatus())) {
						log.info("Account Validation failed for Account no:- {}", request.getPayerAccountNumber());
						continue;
					}
					
					List<IncidentDetailsDto> validateUtr = utrEnquiryService.validateUtr(request);
					List<IncidentDetailsDto> incidents = rrnValidationService.RrnValidationApi(request, bankDetailsDto.getBankCode());
					log.info("List of all valid rrn :- {}", incidents);
					BalanceEnquiryApiResponseDto balance = balanceEnquiryService.getBalance(request);
					if (balance == null) {
						continue;
					}

					SafeExecutor executor = new SafeExecutor(failureProcessor);

					if(!incidents.isEmpty())  incidents.addAll(validateUtr);

					for (IncidentDetailsDto incident : incidents) {

						DisputeRequestDTO disputeRequest = buildDisputeRequest(request, incident, balance,
								accountValidate, bankDetailsDto);
						log.info("Dispute Request :- {}", disputeRequest);

						String disputeToken = tokenService.getToken(disputeRequest);
						if (disputeToken == null) {
							continue; // skip incident
						}

						if (incident.getLayer() > 0) {
							if (disputeRequest.getBalance() > disputeRequest.getDisputeAmount()) {
								executor.safeExecute("processOnlyHoldStatement", disputeRequest,
										() -> transactionService.processOnlyHoldStatement(disputeRequest, disputeToken)
								);
								log.info("Processed HOLD ONLY :- {}", disputeRequest.getRrnTransactionId());
							} else {
								executor.safeExecute("processDispute", disputeRequest,
										() -> transactionService.processDispute(disputeRequest, disputeToken));
							}
						} else {
							executor.safeExecute("layer0ProcessDispute", disputeRequest,
									() -> layer0TransactionService.layer0ProcessDispute(disputeRequest, disputeToken));
						}


					}

					// ✅ Update flags only if all incidents for this acknowledgement are processed
					int updatedHoldFlag = acknowledgementCoreDetailsDao.updateHoldFlagIfAllProcessed(request.getAcknowledgementNo(),
							bankDetailsDto.getBankCode());
					int updatedStatementFlag = acknowledgementCoreDetailsDao.updateStatementFlagIfAllProcessed(request.getAcknowledgementNo(),
							bankDetailsDto.getBankCode());

					if (updatedStatementFlag ==1 && updatedHoldFlag ==1) {
						acknowledgementCoreDetailsDao.updateResponseFlagToPending(request.getAcknowledgementNo(), bankDetailsDto.getBankCode(), request.getPayerAccountNumber());
					}
				}
				}
			}
			log.info("all acknowlegement has processed sucessfully");

		}

	private DisputeRequestDTO buildDisputeRequest(AcknowlegementCoreDetailsDto request, IncidentDetailsDto incident,
			BalanceEnquiryApiResponseDto balance, AccountValidationApiResponse<?> accountValidate,
			BankDetailsDto bankDetailsDto) {
		String numericPart = balance.getResponse().getDfltStr23().replace("CR", "").trim();
		double value = Double.parseDouble(numericPart);
		AccountValidationResDto AccountValidationSucessDto = (AccountValidationResDto) accountValidate.getResponse();
		DisputeRequestDTO dto = new DisputeRequestDTO();
		dto.setAccountNumber(request.getPayerAccountNumber());
		dto.setRrnTransactionId(incident.getRrn());
//		dto.setBalance(value);
		dto.setBalance(0);
		dto.setTransactionDate(incident.getTransactionDate());
		dto.setDisputeAmount(incident.getDisputedAmount());
//		dto.setDisputeAmount(50000);
		dto.setAcknowledgementNo(request.getAcknowledgementNo());
		dto.setJobId(request.getJobId());
		dto.setHoldFlag(request.getHoldFlag());
		dto.setStatementFlag(request.getStatementFlag());
		dto.setMobileNumber(AccountValidationSucessDto.getMobileNum());
		dto.setPanNumber(AccountValidationSucessDto.getPan());
		dto.setBankCode(bankDetailsDto.getBankCode());
		dto.setBankName(bankDetailsDto.getBankName());

		return dto;
	}
}