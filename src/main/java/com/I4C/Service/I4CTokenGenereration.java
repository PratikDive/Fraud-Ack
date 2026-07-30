package com.I4C.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dto.I4CTokenGenerationRequestDto;
import com.I4C.Dto.I4CTokenResponseDto;
import com.I4C.Dto.TokenResponseDto;
import com.I4C.Service.transaction.I4CErrorRequestApiService;
import com.I4C.utils.NicCryptroUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class I4CTokenGenereration {

    WebClient webClient;

    private final NicCryptroUtil cryptroUtil;
    private final I4CErrorRequestApiService i4cErrorRequestProcessor;
    private static final String HEX_KEY = "00112233445566778899AABBCCDDEEFF";

    public String fetchToken() {
        I4CTokenGenerationRequestDto encryptedRequestBody = encryptedRequestBody();
        return callTokenApi(encryptedRequestBody);

    }

    private String callTokenApi(I4CTokenGenerationRequestDto encryptedRequestBody) {
        I4CTokenResponseDto encryptedToken = webClient.post().uri("http://localhost:8080/dummyApi")
                .bodyValue(encryptedRequestBody).retrieve().bodyToMono(I4CTokenResponseDto.class).block();
        String decryptWithKey = cryptroUtil.decryptWithKey(encryptedToken.getData(), HEX_KEY);
        return decryptWithKey;
    }

    private I4CTokenGenerationRequestDto encryptedRequestBody() {
        // DB call
        String hexKey = "00112233445566778899AABBCCDDEEFF";
        String email = "krishna";
        String password = "Feb@12345";
        I4CTokenGenerationRequestDto request = new I4CTokenGenerationRequestDto();
        request.setEmail(cryptroUtil.encryptWithKey(email, hexKey));
        request.setPassword(cryptroUtil.encryptWithKey(password, hexKey));
        return request;

    }

}
