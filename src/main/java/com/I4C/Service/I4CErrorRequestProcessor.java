package com.I4C.Service;

import org.springframework.stereotype.Service;

import com.I4C.Dto.I4CErrorRequest;
import com.I4C.Dto.I4CResponseDto;
import com.I4C.Service.transaction.I4CErrorRequestApiService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class I4CErrorRequestProcessor {

    private final I4CTokenGenereration tokenGenereration;
    private final I4CErrorRequestApiService I4CerrorRequestApiService;

    public I4CResponseDto processRequest(I4CErrorRequest errorRequestBody) {
        String fetchToken = tokenGenereration.fetchToken();
        I4CResponseDto ackByI4C = I4CerrorRequestApiService.initiateErrorRequest(fetchToken, errorRequestBody);
        return ackByI4C;
    }
}
