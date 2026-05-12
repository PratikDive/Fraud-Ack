package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.ImpsApiRequestDto;
import com.I4C.Dto.ImpsApiResponseDto;
import com.I4C.Dto.TransactionDTO;
import com.I4C.Dto.TransactionResponseDTO;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class ImpsService implements PaymentService{

    private final WebClient webClient;

    @Value("${api.imps.url}")
    private String impsUrl;

    public ImpsService(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        ImpsApiRequestDto request = ImpsApiRequestDto.builder()
                .rrn(transactionDTO.getRrn())
                .txndate(transactionDTO.getTransactionDate().format(formatter)).
                build();

        log.info("Calling IMPS API for RRN: {}, txnDate: {}", transactionDTO.getRrn(), transactionDTO.getTransactionDate());


        ImpsApiResponseDto response = webClient.post()
                .uri(impsUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ImpsApiResponseDto.class)
                .block();

        if(response == null){
            log.error("IMPS response returned null for RRN: {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "IMPS response returned null for RRN: " +transactionDTO.getRrn());
        }

        if(!"SUCCESS".equals(response.getStatus()) || response.getData() == null){
            log.error("IMPS Api failed for RRN: {}. Status: {}. Message: {}", transactionDTO.getRrn()
                    , response.getStatus(),response.getMessage());
            throw new ServerDownException("60004", "IMPS API failed: " + response.getMessage());
        }

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setAccountNumber(response.getData().getBeneAccountNumber());
        responseDTO.setIfsc(response.getData().getBeneficiaryBankIfsc());
        responseDTO.setBank(response.getData().getTenant());

        log.info("IMPS API success for RRN: {} → account={}, ifsc={}", transactionDTO.getRrn(),
                response.getData().getBeneAccountNumber(), response.getData().getBeneficiaryBankIfsc());

        return responseDTO;

    }
}
