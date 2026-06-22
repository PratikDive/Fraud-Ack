package com.I4C.Service;

import java.time.Duration;
import java.time.Instant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dto.DisputeRequestDTO;
import com.I4C.Dto.TokenResponseDto;
import com.I4C.exception.ServerDownException;
import com.I4C.utils.I4CErroRequestMapping;

import lombok.RequiredArgsConstructor;
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

	private final WebClient webClient;
	
    private Instant expiryTime;
    
    private String token;
    
    @Autowired
    private ApiFailureProcessor failureProcessor;
    
    @Autowired
    private BankTransactionService bankTransactionService;



    @Value("${api.token.url1}")
    private String tokenUrl;

   
    public synchronized String getToken(DisputeRequestDTO request) {
//        if (token == null || isExpired()) {
            try {
                refreshToken();
            } catch (ServerDownException ex) {
                // Persist error response in DB
                failureProcessor.processFailure(request, ex.getMessage(), ex.getErrorCode());
                // Return null so caller can decide to skip
                return null;
//            }
        }
        return token;
    }

    private boolean isExpired() {
        return expiryTime == null || Instant.now().isAfter(expiryTime);
    }

    private void refreshToken() {
        TokenResponseDto response = webClient.get()
                .uri(tokenUrl)
                .retrieve()
                .bodyToMono(TokenResponseDto.class)
                .block();

        this.token = response.getResponse();
        // Assuming 8 hours validity
        this.expiryTime = Instant.now().plus(Duration.ofHours(8));

        log.info("Token response for dispute : {}", response);
    }

    public synchronized void invalidateToken() {
        this.token = null;
        this.expiryTime = null;
    }
}

