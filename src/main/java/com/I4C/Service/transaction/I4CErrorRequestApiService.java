package com.I4C.Service.transaction;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


import com.I4C.Dto.I4CErrorRequest;
import com.I4C.Dto.I4CResponseDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class I4CErrorRequestApiService {
	
	private final WebClient webClient;
	
	public I4CResponseDto initiateErrorRequest(String token,I4CErrorRequest errorRequest) {
		String fullUrl = "http://localhost:8095/api/requestToI4C";
		return webClient.post().uri(fullUrl).header("Authorization", "Bearer "+ token).bodyValue(errorRequest).retrieve().bodyToMono(I4CResponseDto.class).block();
	}

}
