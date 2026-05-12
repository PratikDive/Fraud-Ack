package com.I4C.Implementation;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.I4C.Dao.BankDetailDao;
import com.I4C.Dto.BankDetailsDto;



@Repository
public class BankDetailDaoImpl implements BankDetailDao {

	
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	public List<BankDetailsDto> getBankDetails() {
		String sql1 = "SELECT * from i4c_bankdetails where STATUS ='A'";

		List<BankDetailsDto> bankDetails = jdbcTemplate.query(sql1, (rs, rowNum) -> {

			BankDetailsDto b = new BankDetailsDto();
			b.setID(rs.getString("ID"));
			b.setBankName(rs.getString("BankName"));
			b.setBankCode(rs.getInt("BankCode"));
			b.setStatus(rs.getString("STATUS"));

			return b;
		});
		return bankDetails;

	}

}
