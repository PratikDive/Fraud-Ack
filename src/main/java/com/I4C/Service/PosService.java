package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.*;
import com.I4C.Dto.transaction.AtmRequestDto;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class PosService implements PaymentService {

    private final WebClient webClient;

    public PosService(WebClient webClient) {
        this.webClient = webClient;
    }

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private BankCode bankContext;


    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO, DisputeRequestDTO request) {

        LocalDateTime transactionDate = transactionDTO.getTransactionDate();

        String formattedDate = transactionDate.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
        );


        log.info("Formatted transaction date: {}", formattedDate);


        AtmRequestDto posRequest = AtmRequestDto.builder()
                .rrn(transactionDTO.getRrn())
                .date(formattedDate)
                .time(transactionDTO.getTransactionTime())
                .channel(transactionDTO.getTransactionType())
                .terminalNumber(transactionDTO.getTerminalNumber())
                .txnAmount(String.valueOf(transactionDTO.getAmount()))
                .build();

        log.info("Calling POS API for RRN: {}, txnDate: {}", transactionDTO.getRrn(), transactionDTO.getTransactionDate());

        log.info("Request for POS : " + posRequest);

        String url = bankConfigService.getByBankCode(bankContext.getCode()).getAtmUrl();

        log.info("POS URL "+ url);

        AtmResponseDto response = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(posRequest)
                .retrieve()
                .bodyToMono(AtmResponseDto.class)
                .block();


        log.info("POS response : " + response);

        if(response == null){
            log.error("POS response returned null for RRN: {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "POS response returned null for RRN: " +transactionDTO.getRrn());
        }

        if(!"SUCCESS".equalsIgnoreCase(response.getRemarks())){
            log.error("POS Api failed for RRN: {}. Status: {}.", transactionDTO.getRrn()
                    , response.getRemarks());
            throw new ServerDownException("60004", "POS API failed: " + response.getRemarks());
        }

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setIfsc(response.getRoot_ifsc_code() != null ? response.getRoot_ifsc_code() : "NA");
        responseDTO.setMid(response.getMid() !=null ? response.getMid() : "NA");
        responseDTO.setTid(response.getTid() != null ? response.getTid()  : "NA");
        responseDTO.setApproval_code(response.getApproval_code() != null ? response.getApproval_code(): "NA");
        responseDTO.setEmail(response.getEmail() != null ? response.getEmail() : "NA");
        responseDTO.setRemarks(response.getRemarks() != null ? response.getRemarks() : "NA");

        log.info("ATM API success for RRN: {} → ifsc={}", transactionDTO.getRrn(),
                response.getRoot_ifsc_code());

        return responseDTO;
    }
}
