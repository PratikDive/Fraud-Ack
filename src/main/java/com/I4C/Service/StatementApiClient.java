package com.I4C.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.I4C.Dto.StatementRequest;
import com.I4C.Dto.StatementResponse;
import com.I4C.exception.ServerDownException;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class StatementApiClient {
	
	 @Value("${api.statement.url}")
	 private String statementUrl;

    private final WebClient webClient;

    public StatementApiClient(WebClient.Builder builder) {
        this.webClient = builder.build();
    }
    
    
    public StatementResponse fetchStatements(String token,StatementRequest request)  {

        log.info("Request for Statement API: {}", request);

    	 StatementResponse response = webClient.post()
                .uri(statementUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(StatementResponse.class)
                .block();

//         log.info("Response from Statement : {}", response);
//        System.out.println(response);
         return response;
		
    }
    
}