package com.I4C.Service;

import com.I4C.Configuration.TokenContext;
import com.I4C.Dto.TokenResponseDto;
import com.I4C.exception.ServerDownException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
public class TokenManager {

    private final WebClient webClient;
    private final BankConfigService bankConfigService;

    // Per-bank token cache
    private final java.util.concurrent.ConcurrentHashMap<Integer, TokenEntry> tokenCache = new java.util.concurrent.ConcurrentHashMap<>();
    private final ReentrantLock refreshLock = new ReentrantLock();

    private static final long TOKEN_TTL_MINUTES = 55;

    @Autowired
    public TokenManager(WebClient webClient, BankConfigService bankConfigService) {
        this.webClient = webClient;
        this.bankConfigService = bankConfigService;
    }

    /**
     * Call this at the START of each bank's processing in OrchestrationService.
     * Sets token in ThreadLocal so any downstream service can access it.
     */
    public void initializeTokenForBank(int bankCode) {
        String token = getOrRefreshToken(bankCode);
        TokenContext.setToken(token);
        TokenContext.setBankCode(bankCode);
    }

    /**
     * Get token from ThreadLocal. Auto-refreshes if expired.
     */
    public String getCurrentToken() {
        Integer bankCode = TokenContext.getBankCode();
        if (bankCode == null) {
            throw new IllegalStateException("No bank code set in context. Call initializeTokenForBank() first.");
        }
        return getOrRefreshToken(bankCode);
    }

    /**
     * Force refresh token for current bank (e.g., after 401)
     */
    public void refreshCurrentToken() {
        Integer bankCode = TokenContext.getBankCode();
        if (bankCode == null) {
            throw new IllegalStateException("No bank code set in context.");
        }
        refreshLock.lock();
        try {
            TokenEntry newEntry = fetchNewToken(bankCode);
            tokenCache.put(bankCode, newEntry);
            TokenContext.setToken(newEntry.getToken());
            log.info("Token force-refreshed for bankCode: {}", bankCode);
        } finally {
            refreshLock.unlock();
        }
    }

    private String getOrRefreshToken(int bankCode) {
        TokenEntry entry = tokenCache.get(bankCode);

        if (entry == null || isExpired(entry)) {
            refreshLock.lock();
            try {
                entry = tokenCache.get(bankCode);
                if (entry == null || isExpired(entry)) {
                    entry = fetchNewToken(bankCode);
                    tokenCache.put(bankCode, entry);
                }
            } finally {
                refreshLock.unlock();
            }
        }

        // Update ThreadLocal with fresh token
        TokenContext.setToken(entry.getToken());
        return entry.getToken();
    }

    private boolean isExpired(TokenEntry entry) {
        return Instant.now().isAfter(entry.getExpiryTime());
    }

    private TokenEntry fetchNewToken(int bankCode) {
        String tokenUrl = bankConfigService.getByBankCode(bankCode).getTokenUrl();
        log.info("Fetching new token for bankCode: {} from URL: {}", bankCode, tokenUrl);

        try {
            TokenResponseDto response = webClient.get()
                    .uri(tokenUrl)
                    .retrieve()
                    .bodyToMono(TokenResponseDto.class)
                    .block();

            if (response == null || response.getResponse() == null) {
                throw new ServerDownException("60002", "Token API returned null for bank: " + bankCode);
            }

            String token = response.getResponse();
            Instant expiry = Instant.now().plus(TOKEN_TTL_MINUTES, ChronoUnit.MINUTES);
            log.info("New token fetched for bankCode: {}, valid until: {}", bankCode, expiry);

            return new TokenEntry(token, expiry);

        } catch (Exception ex) {
            log.error("Failed to fetch token for bankCode: {}", bankCode, ex);
            throw new ServerDownException("60002", "Token API failed for bank: " + bankCode);
        }
    }

    private static class TokenEntry {
        private final String token;
        private final Instant expiryTime;

        TokenEntry(String token, Instant expiryTime) {
            this.token = token;
            this.expiryTime = expiryTime;
        }

        String getToken() { return token; }
        Instant getExpiryTime() { return expiryTime; }
    }
}