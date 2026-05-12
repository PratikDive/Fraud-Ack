package com.I4C.Service;

import com.I4C.Dto.TransactionDTO;
import com.I4C.Dto.TransactionResponseDTO;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.NeftApiRequest;
import com.I4C.Dto.NeftApiResponse;

@Service
@Slf4j
public class NeftService implements PaymentService {

    private final WebClient webClient;

    @Value("${api.Neft.url}")
    private String neftUrl;

    public NeftService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO) {
        // Build NEFT request DTO here
        NeftApiRequest request = new NeftApiRequest();
        request.setDfltStr1(transactionDTO.getRrn()); // UTR
        request.setDt1("12022026"); // example date, replace with formatted txnObj.getTransactionDate()
        request.setAmt1("10");      // example amount, replace with txnObj.getAmount()
        request.setDfltStr3("123456789"); // example account number
        request.setDfltStr13("ICIC0002805"); // example IFSC
        request.setAmt2("0.000");
        request.setErrCode1("");
        request.setSndIfsc("");

        NeftApiResponse response = webClient.post()
                .uri(neftUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(NeftApiResponse.class)
                .block();

        if(response == null){
            log.error("NEFT response returned null for RRN: {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "NEFT response returned null for RRN: " +transactionDTO.getRrn());
        }

        if(!"SUCCESS".equals(response.getStatus()) || response.getResponse() == null){
            log.error("NEFT Api failed for RRN: {}. Status: {}. Message: {}", transactionDTO.getRrn()
                    , response.getStatus(),response.getMessage());
            throw new ServerDownException("60004", "NEFT API failed: " + response.getMessage());
        }

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setAccountNumber(response.getResponse().getDfltStr3());
        responseDTO.setIfsc(response.getResponse().getDfltStr13());

        return responseDTO;
    }
}
