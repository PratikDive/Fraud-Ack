package com.I4C.Configuration;

import java.net.ConnectException;
import java.time.Duration;
import java.util.concurrent.TimeoutException;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.I4C.exception.ServerDownException;

import reactor.util.retry.Retry;

@Configuration
public class AppConfig {
	
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

//    @Bean
//    public WebClient webClient(WebClient.Builder builder) {
//		return builder.build();
//    	
//    }

	@Bean
	public WebClient webClient(WebClient.Builder builder) {
		return builder.filter((request, next) -> next.exchange(request).timeout(Duration.ofSeconds(10))
				.retryWhen(Retry.fixedDelay(3, Duration.ofSeconds(1))
						.filter(ex -> ex instanceof TimeoutException || ex instanceof WebClientRequestException|| ex instanceof ConnectException))
				.onErrorMap(ex -> new ServerDownException("60001", "CBS CONNECTION TIMEOUT"))).build();

	}
}
