package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.AtmResponseDto;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TransactionDTO;
import com.I4C.Dto.TransactionResponseDTO;
import com.I4C.Dto.transaction.AtmRequestDto;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class AtmService implements PaymentService {

    private final WebClient webClient;

    public AtmService(WebClient webClient) {
        this.webClient = webClient;
    }

    @Value("${api.atm.url}")
    private String url;

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO, DisputeRequestDTO requestDTO) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        AtmRequestDto request = AtmRequestDto.builder()
                .rrn(transactionDTO.getRrn())
                .date(transactionDTO.getTransactionDate().format(formatter))
                .time(transactionDTO.getTransactionTime())
                .channel(transactionDTO.getTransactionType())
                .terminalNumber(transactionDTO.getTerminalNumber())
                .txnAmount(String.valueOf(transactionDTO.getAmount()))
                .build();

        log.info("Calling UPI API for RRN: {}, txnDate: {}", transactionDTO.getRrn(), transactionDTO.getTransactionDate());

        AtmResponseDto response = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AtmResponseDto.class)
                .block();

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
//        responseDTO.setIfsc(response.getRoot_ifsc_code());
        responseDTO.setIfsc("API0551051");
        if(response.getAtm_id().isEmpty()){
            responseDTO.setAtmId("4548");
        }
        else {
            responseDTO.setAtmId(response.getAtm_id());
        }

//        responseDTO.setAtmOfBank(response.getAtm_of_bank());
        responseDTO.setAtmOfBank("Maharastra Bank");

        if(response.getPlace_of_atm().isEmpty()){
            responseDTO.setPlaceOfAtm("Nagpur Cheda Nagar");
        }
        else {
            responseDTO.setPlaceOfAtm(response.getPlace_of_atm());
        }

//        responseDTO.setEmail(response.getEmail());
        responseDTO.setEmail("abcd@gmail.com");
        responseDTO.setRemarks(response.getRemarks());


        log.info("ATM API success for RRN: {} → ifsc={}", transactionDTO.getRrn(),
                response.getRoot_ifsc_code());

        return responseDTO;
    }


}
