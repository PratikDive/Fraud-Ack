package com.I4C.Service;

import com.I4C.Dto.BankCode;
import com.I4C.Dto.RtgsIfscRequestDto;
import com.I4C.Dto.RtgsIfscResponseDto;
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
public class RtgsIfsService {

    private final WebClient webClient;

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private BankCode bankContext;

    public RtgsIfsService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public RtgsIfscResponseDto responseDto(String token, String ifscCode) {

        RtgsIfscRequestDto requestDto = new RtgsIfscRequestDto();
        requestDto.setIfscCode(ifscCode);

        String rtgsIfscUrl = bankConfigService.getByBankCode(bankContext.getCode()).getRtgsIfscUrl();

            log.info("RTGS IFSC URL " + rtgsIfscUrl);

        RtgsIfscResponseDto response = webClient.post()
                .uri(rtgsIfscUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .retrieve()
                .bodyToMono(RtgsIfscResponseDto.class)
                .block();

        log.info("RTGS IFSC response : {}", response);

        if (response == null) {
            log.error("RTGS Bank Code response returned null for IFSC: {}", ifscCode);
            throw new ServerDownException("60004", "RTGS Bank Code response returned null for IFSC: " + ifscCode);
        }

        if (!"SUCCESS".equals(response.getStatus()) || response.getStatus() == null) {
            log.error("RTGS Bank Code Api failed for IFSC : {}. Status: {}. Message: {}", ifscCode
                    , response.getStatus(), response.getMessage());
            throw new ServerDownException("60004", "RTGS Bank Code API failed: " + response.getMessage());
        }

        return response;
    }

}
