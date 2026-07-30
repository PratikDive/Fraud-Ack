package com.I4C.Service;

import com.I4C.Configuration.CbsTokenManager;
import com.I4C.Dto.*;
import com.I4C.Service.transaction.TokenApiService;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.PaymentService;

@Service
@Slf4j
public class NeftService implements PaymentService {

    private final WebClient webClient;

    @Autowired
    private TokenApiService tokenApiService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private BankCode bankContext;

    @Autowired
    private CbsTokenManager cbsTokenManager;


    public NeftService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO, DisputeRequestDTO requestDTO) {
        // Build NEFT request DTO here
        NeftApiRequest request = new NeftApiRequest();
        request.setDfltStr1(transactionDTO.getRrn()); // UTR
        request.setDt1(transactionDTO.getTransactionTime()); // example date, replace with formatted txnObj.getTransactionDate()
        request.setAmt1(String.valueOf(transactionDTO.getAmount()));      // example amount, replace with txnObj.getAmount()
        request.setDfltStr3(requestDTO.getAccountNumber()); // example account number
        request.setDfltStr13(requestDTO.getIfscCode()); // example IFSC
        request.setAmt2("0.000");
        request.setErrCode1("");
        request.setSndIfsc("");

        String neftUrl = bankConfigService.getByBankCode(bankContext.getCode()).getNeftUrl();
//        log.info("NEFT URL " + neftUrl);

        NeftApiResponse response = webClient.post()
                .uri(neftUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(NeftApiResponse.class)
                .block();

//        log.info("NEFT Response: {}", response);

        if (response == null) {
            log.error("NEFT response returned null for RRN: {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "NEFT response returned null for RRN: " + transactionDTO.getRrn());
        }

        if (!"SUCCESS".equals(response.getStatus())) {
            log.error("NEFT Api failed for RRN: {}. Status: {}. Message: {}", transactionDTO.getRrn()
                    , response.getStatus(), response.getMessage());
            throw new ServerDownException("60004", "NEFT API failed: " + response.getMessage());
        }

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setAccountNumber(response.getResponse().getDfltStr3() != null ? response.getResponse().getDfltStr3() : null);
        responseDTO.setIfsc(response.getResponse().getDfltStr13() != null ? response.getResponse().getDfltStr13() : null);

        return responseDTO;
    }
}
