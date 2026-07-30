package com.I4C.Repository;

import com.I4C.Dto.BankIfscDetailsDto;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;


@Repository
@RequiredArgsConstructor
public class BankIfscDetailsRepo {

    private final JdbcTemplate jdbcTemplate;

    public BankIfscDetailsDto getBankDetails(String ifsc) {

        String sql = """
            SELECT
                bm.bank_id,
                bc.code,
                bc.bank_name
            FROM bank_master bm
            JOIN bank_code bc
                ON bc.ifsc_code = SUBSTRING(bm.ifsc_code,1,4)
            WHERE bm.ifsc_code = ?
            LIMIT 1
            """;

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) -> new BankIfscDetailsDto(
                        rs.getInt("bank_id"),
                        rs.getString("code"),
                        rs.getString("bank_name")
                ),
                ifsc
        );
    }

}

