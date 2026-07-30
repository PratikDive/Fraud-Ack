package com.I4C.Configuration;

import org.springframework.stereotype.Component;

@Component
public class TokenContext {

    // ThreadLocal ensures each thread has its own token (safe for concurrent bank processing)
    private static final ThreadLocal<String> TOKEN_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Integer> BANK_CODE_HOLDER = new ThreadLocal<>();

    public static void setToken(String token) {
        TOKEN_HOLDER.set(token);
    }

    public static String getToken() {
        return TOKEN_HOLDER.get();
    }

    public static void setBankCode(int bankCode) {
        BANK_CODE_HOLDER.set(bankCode);
    }

    public static Integer getBankCode() {
        return BANK_CODE_HOLDER.get();
    }

    public static void clear() {
        TOKEN_HOLDER.remove();
        BANK_CODE_HOLDER.remove();
    }
}