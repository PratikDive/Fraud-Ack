package com.I4C.Service;

import com.I4C.Dto.TransactionDTO;
import com.I4C.Dto.TransactionResponseDTO;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.XSlf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.RtgsApiRequest;
import com.I4C.Dto.RtgsApiResponse;

@Service
@Slf4j
public class RtgsService implements PaymentService {

    private final WebClient webClient;

    @Value("${api.Rtgs.url}")
    private String rtgsUrl;

    public RtgsService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO ) {
        // Build RTGS request DTO here
        RtgsApiRequest request = new RtgsApiRequest();
        request.setDfltStr1(transactionDTO.getRrn()); // UTR
        request.setDt1("12022026");
        request.setAmt1("10");      // example amount
        request.setDfltStr3("123456789"); // example account number
        request.setDfltStr13("ICIC0002805"); // example IFSC
        request.setAmt2("0.000");
        request.setSndIfsc("");

        RtgsApiResponse response = webClient.post()
                .uri(rtgsUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(RtgsApiResponse.class)
                .block();

        if(response == null){
            log.error("RTGS response returned null for RRN: {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "RTGS response returned null for RRN: " +transactionDTO.getRrn());
        }

        if(!"SUCCESS".equals(response.getStatus()) || response.getResponse() == null){
            log.error("RTGS Api failed for RRN: {}. Status: {}. Message: {}", transactionDTO.getRrn()
                    , response.getStatus(),response.getMessage());
            throw new ServerDownException("60004", "RTGS API failed: " + response.getMessage());
        }

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setAccountNumber(response.getResponse().getDfltStr3());
        responseDTO.setIfsc(response.getResponse().getDfltStr13());

        return responseDTO;
    }
}
