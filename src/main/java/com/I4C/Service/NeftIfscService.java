package com.I4C.Service;


import com.I4C.Dto.BankCode;
import com.I4C.Dto.NeftIfscRequestDto;
import com.I4C.Dto.NeftIfscResponseDto;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
public class NeftIfscService {


    private final WebClient webClient;

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private BankCode bankContext;

    public NeftIfscService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public NeftIfscResponseDto responseDto(String token, String ifscCode) {

        NeftIfscRequestDto requestDto = new NeftIfscRequestDto();
        requestDto.setIfscCode(ifscCode);

        log.info("Request for NEFT IFSC : {}", requestDto);

        String neftIfscUrl = bankConfigService.getByBankCode(bankContext.getCode()).getNeftIfscUrl();
        log.info("NEFT URL " + neftIfscUrl);

        NeftIfscResponseDto response = webClient.post()
                .uri(neftIfscUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .retrieve()
                .bodyToMono(NeftIfscResponseDto.class)
                .block();

        log.info("response for NEFT IFSC : {}", response);

        if (response == null) {
            log.error("NEFT Bank Code response returned null for IFSC: {}", ifscCode);
            throw new ServerDownException("60004", "NEFT Bank Code response returned null for IFSC: " + ifscCode);
        }

        if (!"SUCCESS".equals(response.getStatus()) || response.getStatus() == null) {
            log.error("NEFT Bank Code Api failed for IFSC : {}. Status: {}. Message: {}", ifscCode
                    , response.getStatus(), response.getMessage());
            throw new ServerDownException("60004", "NEFT Bank Code API failed: " + response.getMessage());
        }

        return response;
    }


}
