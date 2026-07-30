package com.I4C.Configuration;

import com.I4C.Dto.BankDetailsDto;
import com.I4C.Service.BankConfigService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class CbsConnectionManager {

    @Autowired
    private BankConfigService bankConfigService;

    // bankCode → JdbcTemplate. Built ONCE per bank, reused after that.
    private final Map<Integer, JdbcTemplate> jdbcTemplateCache = new ConcurrentHashMap<>();

    // bankCode → DataSource. Kept separately so we can close() it if needed.
    private final Map<Integer, HikariDataSource> dataSourceCache = new ConcurrentHashMap<>();

    // ── This is what CbsRepository calls ───────────────────────────────────
    public JdbcTemplate getJdbcTemplate(int bankCode) {

        // computeIfAbsent = thread-safe, builds connection pool only the
        // FIRST time this bankCode is requested. Every call after that
        // just returns the cached JdbcTemplate — no new pool created.
        return jdbcTemplateCache.computeIfAbsent(bankCode, code -> {

            BankDetailsDto bankDetails = bankConfigService.getByBankCode(code);

            log.info("Creating new CBS connection pool for bankCode: {} ({})",
                    code, bankDetails.getBankName());

            HikariDataSource dataSource = buildDataSource(bankDetails);
            dataSourceCache.put(code, dataSource);

            return new JdbcTemplate(dataSource);
        });
    }

    // ── Builds one connection pool from bank-specific credentials ──────────
    private HikariDataSource buildDataSource(BankDetailsDto bankDetails) {

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(bankDetails.getCbsJdbcUrl());
        config.setUsername(bankDetails.getCbsUsername());
        config.setPassword(bankDetails.getCbsPassword());
        
        config.setDriverClassName("oracle.jdbc.OracleDriver");

        // Small pool per bank — multiply by number of banks, keep this low
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(15000);     // 15 seconds
        config.setPoolName("CBS-Pool-" + bankDetails.getBankCode());

        log.info("CBS Connection config : "+ config);
        log.info("CBS Database config Password : "+ config.getPassword());

        log.info("JDBC URL      : {}", bankDetails.getCbsJdbcUrl());
        log.info("Username      : {}", bankDetails.getCbsUsername());
        log.info("Password: {}", bankDetails.getCbsPassword());
        log.info("Password Empty: {}",
                bankDetails.getCbsPassword() != null &&
                        bankDetails.getCbsPassword().isEmpty());

        return new HikariDataSource(config);
    }

    // ── Use if a bank's credentials change and you need to rebuild ─────────
    public void evict(int bankCode) {
        jdbcTemplateCache.remove(bankCode);
        HikariDataSource removed = dataSourceCache.remove(bankCode);
        if (removed != null) {
            removed.close();
            log.info("Closed CBS connection pool for bankCode: {}", bankCode);
        }
    }

    // ── Call on app shutdown to release all pools cleanly ───────────────────
    public void closeAll() {
        dataSourceCache.values().forEach(HikariDataSource::close);
        dataSourceCache.clear();
        jdbcTemplateCache.clear();
    }
}