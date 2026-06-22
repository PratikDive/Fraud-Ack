package com.I4C.Configuration;


import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class CbsDataSourceConfig {

    @Bean(name = "primaryDataSource")
    @Primary                                          // ← KEY: JPA uses this one
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource primaryDataSource() {
        return DataSourceBuilder.create()
                .type(com.zaxxer.hikari.HikariDataSource.class).build();
    }

    // ── CBS DataSource ────────────────────────────────────────────────────
    @Bean(name = "cbsDataSource")
    @ConfigurationProperties(prefix = "cbs.datasource")
    public DataSource cbsDataSource() {
        return DataSourceBuilder.create()
                .type(com.zaxxer.hikari.HikariDataSource.class).build();
    }

    // ── Primary JdbcTemplate — existing DAOs use this ─────────────────────
    @Bean(name = "jdbcTemplate")
    @Primary
    public JdbcTemplate jdbcTemplate(
            @Qualifier("primaryDataSource") DataSource primaryDataSource) {
        return new JdbcTemplate(primaryDataSource);
    }

    // ── CBS JdbcTemplate — only CbsRepository uses this ──────────────────
    @Bean(name = "cbsJdbcTemplate")
    public JdbcTemplate cbsJdbcTemplate(
            @Qualifier("cbsDataSource") DataSource cbsDataSource) {
        return new JdbcTemplate(cbsDataSource);
    }
}