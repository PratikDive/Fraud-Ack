package com.I4C.Service;

import java.time.LocalDateTime;

import lombok.extern.slf4j.Slf4j;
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

    private final HoldService setHoldService;
    private final TokenService tokenService;


    @Override
    public HoldTransactionDTO process(String token, DisputeRequestDTO request, TransactionDTO txnObj) {
        SetHoldResponse holdResponse;
        try {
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
        holdTxn.setTransactionDatetime(LocalDateTime.now());
        holdTxn.setRemarks("I4C " + request.getAcknowledgementNo() + " " + request.getRrnTransactionId());
        holdTxn.setRootEffectiveBalance(request.getBalance());
        holdTxn.setRootIfscCode(request.getIfscCode());
        holdTxn.setPhoneNumber("7973748131");
        holdTxn.setEmail("NA");
        holdTxn.setPanNumber("ADDPE4220C");
        holdTxn.setCbsCustNum(holdResponse.getResponse().getCustNum());
        holdTxn.setType(txnObj.getTransactionType());
        

        return holdTxn;
    }
}