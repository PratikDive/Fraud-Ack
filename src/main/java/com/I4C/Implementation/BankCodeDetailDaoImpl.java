package com.I4C.Implementation;


import com.I4C.Dao.BankCodeDetailDao;
import com.I4C.Dto.BankCodeDetailsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BankCodeDetailDaoImpl implements BankCodeDetailDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<BankCodeDetailsDto> getBankCodeDetails() {

        String sql = "SELECT * from bank_code_details";

        List<BankCodeDetailsDto> bankDetails = jdbcTemplate.query(sql, (rs, rowNum) -> {

            BankCodeDetailsDto dto = new BankCodeDetailsDto();
            dto.setId(rs.getInt("id"));
            dto.setBankCode(rs.getInt("bank_code"));
            dto.setBankName(rs.getString("bank_name"));
            dto.setCode(rs.getString("code"));
            dto.setIfscCode(rs.getString("ifsc_code"));

            return dto;

        });


        return bankDetails;
    }
}
