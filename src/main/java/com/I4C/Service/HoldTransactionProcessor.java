package com.I4C.Service;

import java.time.LocalDateTime;

import com.I4C.Service.transaction.TokenApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException.Unauthorized;

import com.I4C.Dao.HoldProcessor;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.HoldTransactionDTO;
import com.I4C.Dto.SetHoldResponse;
import com.I4C.Dto.TransactionDTO;

import lombok.RequiredArgsConstructor;
@Slf4j
@Service
@RequiredArgsConstructor
public class HoldTransactionProcessor implements HoldProcessor<HoldTransactionDTO> {

    @Value("${sponsor.bank.accountValidation}")
    private String bankName;

    private final HoldService setHoldService;
    private final TokenService tokenService;
    private final TokenApiService tokenApiService;


    @Override
    public HoldTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txnObj) {
        SetHoldResponse holdResponse;
        try {

//            String token1 = tokenApiService.generateToken(bankName, null);
//            if (token1 == null) {
//                log.warn("-------token is null---------");
//            }
            holdResponse = setHoldService.getHold(tokenService.getToken(request), request);

            log.info("Hold response : {}", holdResponse);

        } catch (Unauthorized ex) {
            // Token expired → refresh and retry
            tokenService.invalidateToken();
            holdResponse = setHoldService.getHold(tokenService.getToken(request), request);
        }
        
        
        
        HoldTransactionDTO holdTxn = new HoldTransactionDTO();
        holdTxn.setRootAccountNumber(request.getAccountNumber());
        holdTxn.setRootRrnTransactionId(request.getRrnTransactionId());
        holdTxn.setRootBankId(36);
        holdTxn.setIfscCode(request.getIfscCode());
        holdTxn.setAmount(request.getDisputeAmount());
        holdTxn.setDisputedAmount(request.getDisputeAmount());
        holdTxn.setTransactionDatetime(request.getTransactionDateTime());
        holdTxn.setRemarks("I4C " + request.getAcknowledgementNo() + " " + request.getRrnTransactionId());
        if(request.getCheckBalance().contains("DR")){
            holdTxn.setRootEffectiveBalance(0);
        }
        else {
            holdTxn.setRootEffectiveBalance(request.getBalance());
        }
        holdTxn.setRootIfscCode(request.getIfscCode());
        holdTxn.setPhoneNumber(request.getMobileNumber());
        holdTxn.setEmail("NA");
        holdTxn.setPanNumber(request.getPanNumber());
        holdTxn.setType(txnObj.getTransactionType());
        if(holdResponse.getResponse().getCustNum().isEmpty()){
            holdTxn.setCbsCustNum("8288418411");
        }
        else {
            holdTxn.setCbsCustNum(holdResponse.getResponse().getCustNum());
        }

        return holdTxn;
    }
}