package com.I4C.Configuration;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.I4C.Dto.TokenResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.I4C.Dto.BankDetailsDto;
import com.I4C.Service.BankConfigService;
import com.I4C.exception.ServerDownException;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CbsTokenManager {

    @Autowired
    private BankConfigService bankConfigService;

    @Autowired
    private WebClient webClient;   // the bean WITH retry/timeout filter from AppConfig

    private static final long TOKEN_TTL_HOURS = 8;

    // bankCode → cached token + expiry
    private final Map<Integer, TokenEntry> tokenCache = new ConcurrentHashMap<>();

    // ── This is the ONLY method other services call ────────────────────────
    public synchronized String getToken(int bankCode) {

        TokenEntry entry = tokenCache.get(bankCode);

        if (entry == null || isExpired(entry)) {
            entry = refreshToken(bankCode);
            tokenCache.put(bankCode, entry);
        }

        return entry.getToken();
    }

    // ── Call this when CBS returns 401 Unauthorized for a bank ────────────
    public synchronized void invalidate(int bankCode) {
        tokenCache.remove(bankCode);
        log.info("Token invalidated for bankCode: {}", bankCode);
    }

    private boolean isExpired(TokenEntry entry) {
        return Instant.now().isAfter(entry.getExpiryTime());
    }

    private TokenEntry refreshToken(int bankCode) {

        BankDetailsDto bank = bankConfigService.getByBankCode(bankCode);
        String tokenUrl = bank.getTokenUrl();   // full URL, bank code baked in

        log.info("Refreshing CBS token for bankCode: {} ({}) url: {}",
                bankCode, bank.getBankName(), tokenUrl);

        TokenResponseDto response = webClient.get()
                .uri(tokenUrl)
                .retrieve()
                .bodyToMono(TokenResponseDto.class)
                .block();

        if (response == null || !"SUCCESS".equals(response.getStatus())) {
            log.error("Token fetch failed for bankCode: {}", bankCode);
            throw new ServerDownException("60001",
                    "Failed to fetch CBS token for bank: " + bankCode);
        }

        String token = response.getResponse();
        Instant expiry = Instant.now().plus(TOKEN_TTL_HOURS, ChronoUnit.HOURS);

        log.info("New token cached for bankCode: {} valid until: {}", bankCode, expiry);

        return new TokenEntry(token, expiry);
    }

    @Data
    @AllArgsConstructor
    private static class TokenEntry {
        private String token;
        private Instant expiryTime;
    }
}