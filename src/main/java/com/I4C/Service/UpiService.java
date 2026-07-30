package com.I4C.Service;

import com.I4C.Dao.PaymentService;
import com.I4C.Dto.*;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHeaders;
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
public class UpiService implements PaymentService {

    private final WebClient webClient;

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private BankCode bankContext;

    public UpiService(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public TransactionResponseDTO fetchAccountAndIfsc(String token, TransactionDTO transactionDTO, DisputeRequestDTO requestDTO) {

//        if (bankCode.getCode() == 1073 || bankCode.getCode() == 214) {

        LocalDateTime transactionDate = transactionDTO.getTransactionDate();

        String formattedDate = transactionDate.format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd")
        );

        log.info("Formatted transaction date: {}", formattedDate);


        UpiRequestDto request = UpiRequestDto.builder()
                .rrn(transactionDTO.getRrn())
                .date(formattedDate)
                .amount(String.format("%.2f", transactionDTO.getAmount()))
                .payeeVpa(transactionDTO.getUpiHandle())
                .build();

        log.info("UPI request " + request);

        log.info("Calling UPI API for RRN: {}, txnDate: {}", transactionDTO.getRrn(), transactionDTO.getTransactionDate());

        String upiMobileWareUrl = bankConfigService.getByBankCode(bankContext.getCode()).getUpiMobileWareUrl();
        String header = bankConfigService.getByBankCode(bankContext.getCode()).getUpiMobileWareHeader();

        log.info("UPI URL " + upiMobileWareUrl);

        UpiApiResponse response = webClient.post()
                .uri(upiMobileWareUrl)
                .header(HttpHeaders.AUTHORIZATION, header)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UpiApiResponse.class)
                .block();

        log.info("UPI API response {}", response);

        if (response == null) {
            log.error("UPI response returned null for RRN : {}", transactionDTO.getRrn());
            throw new ServerDownException("60004", "UPI response returned null for RRN: " + transactionDTO.getRrn());
        }

        if (!"SUCCESS".equalsIgnoreCase(response.getStatus())) {
            log.error("UPI Api failed for RRN: {}. Code: {}. Message: {}", transactionDTO.getRrn()
                    , response.getErrorCode(), response.getErrorMsg());
            throw new ServerDownException("60004", "UPI API failed: " + response.getErrorMsg());
        }

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();

        if ("3".equals(response.getErrorCode()) ||
                "No records found".equals(response.getErrorMsg())) {
            log.error("UPI Api failed for RRN: {}. Code: {}. Message: {}", transactionDTO.getRrn()
                    , response.getErrorCode(), response.getErrorMsg());
            throw new ServerDownException("60004", "UPI API failed: " + response.getErrorMsg());
        }


        if ("0".equals(response.getErrorCode()) ||
                "SUCCESS".equals(response.getErrorMsg())) {
            for (UpiApiResponse.TransactionDetails txn : response.getTransactionDetails()) {
                responseDTO.setAccountNumber(txn.getPayeeAccountNumber() != null ? txn.getPayeeAccountNumber() : null);
                responseDTO.setIfsc(txn.getIfscCode() != null ? txn.getIfscCode() : null);
            }

        }

        return responseDTO;
//        }

//        else {
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
//
//            UpiRequestDto request = UpiRequestDto.builder()
//                    .rrn(transactionDTO.getRrn())
//                    .txnDate(transactionDTO.getTransactionDate().format(formatter))
//                    .amount(String.valueOf(transactionDTO.getAmount()))
//                    .payeeVpa(transactionDTO.getUpiHandle())
//                    .build();
//
//            log.info("Calling UPI API for  RRN: {}, txnDate: {}", transactionDTO.getRrn(), transactionDTO.getTransactionDate());
//
//
//            UpiApiResponse response = webClient.post()
//                    .uri(oliveUrl)
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .bodyValue(request)
//                    .retrieve()
//                    .bodyToMono(UpiApiResponse.class)
//                    .block();
//
//            if (response == null) {
//                log.error("UPI response returned null for RRN: {}", transactionDTO.getRrn());
//                throw new ServerDownException("60004", "UPI response returned null for RRN: " + transactionDTO.getRrn());
//            }
//
//            if (!"SUCCESS".equals(response.getStatus()) || response.getData() == null) {
//                log.error("IMPS Api failed for RRN: {}. Status: {}. Message: {}", transactionDTO.getRrn()
//                        , response.getStatus(), response.getMessage());
//                throw new ServerDownException("60004", "IMPS API failed: " + response.getMessage());
//            }
//
//            TransactionResponseDTO responseDTO = new TransactionResponseDTO();
//            responseDTO.setAccountNumber(response.getData().getCreditAccount());
//            responseDTO.setIfsc(response.getData().getIfsc());
//
//
//            log.info("IMPS API success for RRN: {} → account={}, ifsc={}", transactionDTO.getRrn(),
//                    response.getData().getCreditAccount(), response.getData().getIfsc());
//
//            return responseDTO;
//        }

    }
}
