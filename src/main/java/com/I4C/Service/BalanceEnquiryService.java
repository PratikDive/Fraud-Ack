package com.I4C.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.BalanceEnquiryApiResponseDto;
import com.I4C.Dto.BalanceEnquiryRequestDto;
import com.I4C.Dto.TokenResponseDto;
import com.I4C.Service.transaction.BalanceEnquiryApiService;
import com.I4C.Service.transaction.TokenApiService;

import lombok.RequiredArgsConstructor;

import static java.lang.Long.*;

@Service
@RequiredArgsConstructor
public class BalanceEnquiryService {


    private final TokenApiService tokenApiService;
    private final BalanceEnquiryApiService apiService;
    private final BalanceEnquiryApiService balanceEnquiryService;

    @Value("${sponser.bank}")
    String bankName;

    public BalanceEnquiryApiResponseDto getBalance(AcknowlegementCoreDetailsDto PendingRequest) {
        long accountNumber = parseLong(PendingRequest.getPayerAccountNumber());
//		long accountNumber = 118012673675L;

        //	TokenResponseDto Token = tokenApiService.generateToken(bankName);
        BalanceEnquiryRequestDto getbalanceFetchPayload = getbalanceFetchPayload(accountNumber);
        //309000512392L
        BalanceEnquiryApiResponseDto fetchBalance2 = balanceEnquiryService.fetchBalance2(HttpMethod.POST, getbalanceFetchPayload, bankName, PendingRequest);
        System.out.println(fetchBalance2);
        return fetchBalance2;

    }


    private BalanceEnquiryRequestDto getbalanceFetchPayload(long accountNo) {
        BalanceEnquiryRequestDto shortEnquiryRequest = new BalanceEnquiryRequestDto();
        shortEnquiryRequest.setAcctNum(accountNo);
        shortEnquiryRequest.setEnquiryOptn1("1");
        shortEnquiryRequest.setDfltInt1(0);
        shortEnquiryRequest.setDfltInt2(0);
        shortEnquiryRequest.setDfltStr1("");
        //	log.info("balance fetch api request body is ",shortEnquiryRequest);
        return shortEnquiryRequest;
    }
}
