package com.I4C.Service;

import java.util.List;

import com.I4C.Service.transaction.TokenApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dto.AccountDetailsDto;
import com.I4C.Dto.BankTransaction;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.SetHoldRequest;
import com.I4C.Dto.SetHoldResponse;
import com.I4C.exception.ServerDownException;
import com.I4C.utils.I4CErroRequestMapping;

import lombok.RequiredArgsConstructor;

@Slf4j
@Service
@RequiredArgsConstructor
public class HoldService {

    private final WebClient webClient;
	private final I4CErroRequestMapping i4cErroRequestMapping;
	private final BankTransactionDao bankTransactionDao;
    private final TokenApiService tokenApiService;

    @Value("${sponsor.bank.accountValidation}")
    private String bankName;

    @Value("${api.Hold.url}")
    private String holdUrl;

//    public HoldService(WebClient.Builder builder) {
//        this.webClient = builder.build();
//        
//    }

    public SetHoldResponse getHold(String token, DisputeRequestDTO dispRequest) {
        // Fetch values from DB
//        AccountDetailsDto account = accountService.getAccountDetails(accountId);

        SetHoldRequest request = new SetHoldRequest();
        request.setAcctNum1(dispRequest.getAccountNumber());
//        request.setSign31("0.01");  //check
        request.setSign31(String.valueOf(dispRequest.getDisputeAmount()));  //check
        request.setDfltStr1("");
        request.setDfltStr2("");
        request.setAcctNum2("");
        request.setDt1("");
        request.setDfltStr3("");
        request.setDfltStr4("N");
        request.setRsn("I4C " + dispRequest.getAcknowledgementNo() + " " + dispRequest.getRrnTransactionId());

        log.info("Request for HOLD API: {}", request);;
        
        return webClient.post()
                .uri(holdUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(SetHoldResponse.class)
                .block(); // blocking call, similar to RestTemplate
        }
        	
        
    }

