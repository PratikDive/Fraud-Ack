package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.*;
import com.I4C.Dto.transaction.AtmRequestDto;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class AtmService implements PaymentService {

    private final WebClient webClient;

    public AtmService(WebClient webClient) {
        this.webClient = webClient;
    }

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private BankCode bankContext;

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO, DisputeRequestDTO requestDTO) {

        LocalDateTime transactionDate = transactionDTO.getTransactionDate();

        String formattedDate = transactionDate.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
        );


        log.info("Formatted transaction date: {}", formattedDate);


        AtmRequestDto request = AtmRequestDto.builder()
                .rrn(transactionDTO.getRrn())
                .date(formattedDate)
                .time(transactionDTO.getTransactionTime())
                .channel(transactionDTO.getTransactionType())
                .terminalNumber(transactionDTO.getTerminalNumber())
                .txnAmount(String.valueOf(transactionDTO.getAmount()))
                .build();

        log.info("Calling ATM API for RRN: {}, txnDate: {}", transactionDTO.getRrn(), transactionDTO.getTransactionDate());

        log.info("Request for ATM : " + request);

        String url = bankConfigService.getByBankCode(bankContext.getCode()).getAtmUrl();

        log.info("ATM URL "+ url);

        AtmResponseDto response = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AtmResponseDto.class)
                .block();


        log.info("ATM response : " + response);

        if(response == null){
            log.error("ATM response returned null for RRN: {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "ATM response returned null for RRN: " +transactionDTO.getRrn());
        }

        if(!"SUCCESS".equalsIgnoreCase(response.getRemarks())){
            log.error("ATM Api failed for RRN: {}. Status: {}.", transactionDTO.getRrn()
                    , response.getRemarks());
            throw new ServerDownException("60004", "ATM API failed: " + response.getRemarks());
        }
        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setIfsc(response.getRoot_ifsc_code() != null ? response.getRoot_ifsc_code() : null);
        responseDTO.setAtmId(response.getAtm_id() !=null ? response.getAtm_id() : null);
        responseDTO.setAtmOfBank(response.getAtm_of_bank() != null ? response.getAtm_id() : null);
        responseDTO.setPlaceOfAtm(response.getPlace_of_atm() != null ? response.getPlace_of_atm() : null);
        responseDTO.setEmail(response.getEmail() != null ? response.getEmail() : null);
        responseDTO.setRemarks(response.getRemarks() != null ? response.getRemarks() : null);

        log.info("ATM API success for RRN: {} → ifsc={}", transactionDTO.getRrn(),
                response.getRoot_ifsc_code());

        return responseDTO;
    }


}
