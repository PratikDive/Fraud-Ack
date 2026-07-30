package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.*;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class ImpsService implements PaymentService {

    private final WebClient webClient;

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private BankCode bankContext;

    public ImpsService(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO, DisputeRequestDTO requestDTO) {


        LocalDateTime transactionDate = transactionDTO.getTransactionDate();

        String formattedDate = transactionDate.format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );

        log.info("Formatted transaction date: {}", formattedDate);



        ImpsApiRequestDto request = ImpsApiRequestDto.builder()
                .rrn(transactionDTO.getRrn())
                .txndate(formattedDate).
                build();

        log.info("IMPS Request " + request);

        log.info("Calling IMPS API for RRN: {}, txnDate: {}", transactionDTO.getRrn(), transactionDTO.getTransactionDate());

        String impsUrl = bankConfigService.getByBankCode(bankContext.getCode()).getImpsUrl() + request.getRrn();

        log.info("IMPS URL "+ impsUrl);

        ImpsApiResponseDto response = webClient.post()
                .uri(impsUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ImpsApiResponseDto.class)
                .block();

        log.info("Response for IMPS : " + response);

        if (response == null) {
            log.error("IMPS response returned null for RRN: {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "IMPS response returned null for RRN: " + transactionDTO.getRrn());
        }

        if (!"SUCCESS".equals(response.getStatus()) || response.getData() == null) {
            log.error("IMPS Api failed for RRN: {}. Status: {}. Message: {}", transactionDTO.getRrn()
                    , response.getStatus(), response.getMessage());
            throw new ServerDownException("60004", "IMPS API failed: " + response.getMessage());
        }

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        if (response.getData() == null || response.getData().getBeneAccountNumber() == null) {
            responseDTO.setAccountNumber(null);
        } else {
            responseDTO.setAccountNumber(response.getData().getBeneAccountNumber());
        }

        if (response.getData() == null || response.getData().getBeneficiaryBankIfsc() == null) {
            responseDTO.setIfsc(null);
        } else {
            responseDTO.setIfsc(response.getData().getBeneficiaryBankIfsc());
        }
        if (response.getData() == null || response.getData().getTenant() == null) {
            responseDTO.setBank(null);
        } else {
            responseDTO.setBank(response.getData().getTenant());
        }


//        log.info("IMPS API success for RRN: {} → account={}, ifsc={}", transactionDTO.getRrn(),
//                response.getData().getBeneAccountNumber(), response.getData().getBeneficiaryBankIfsc());

        log.info("IMPS API success ");
        return responseDTO;

    }
}
