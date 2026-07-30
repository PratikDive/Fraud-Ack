package com.I4C.Service;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.IncidentDetailsDto;
import com.I4C.Dto.RrnValidationRequestDto;
import com.I4C.Dto.RrnValidationResponseDto;
import com.I4C.Dto.TokenResponseDto;
import com.I4C.Service.transaction.RrnValidationApiService;
import com.I4C.Service.transaction.TokenApiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RrnValidationService {
    private final TokenApiService tokenApiService;
    private final RrnValidationApiService rrnValidationApiService;

    @Value("${api.rrn.validation.url}")
    String RrrnValidationUrl;
    @Value("${sponsor.bank.rrnValidation}")
    String bankName;


    public List<IncidentDetailsDto> RrnValidationApi(AcknowlegementCoreDetailsDto PendingRequest, int bankcode) {
        List<IncidentDetailsDto> validateRrn = rrnValidationApiService.validateRrn(PendingRequest, bankcode);

        return validateRrn;
    }


}
