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
			b.setBankUrlCode(rs.getString("BankUrlCode"));
			b.setCbsJdbcUrl(rs.getString("CbsJdbcUrl"));
			b.setCbsUsername(rs.getString("CbsUsername"));
			b.setCbsPassword(rs.getString("CbsPassword"));
			b.setCbsSID(rs.getString("CbsSID"));
			b.setInstNo(rs.getString("InstNo"));

			b.setTokenUrl(rs.getString("TOKEN_URL"));
			b.setBalanceUrl(rs.getString("BALANCE_URL"));
			b.setAccountValidationUrl(rs.getString("ACCOUNT_VALIDATION_URL"));
			b.setHoldUrl(rs.getString("HOLD_URL"));

			b.setImpsUrl(rs.getString("IMPS_URL"));
			b.setImpsTenant(rs.getString("IMPS_TENANT"));

			b.setUpiMobileWareUrl(rs.getString("UPI_MOBILEWARE_URL"));
			b.setUpiOliveUrl(rs.getString("UPI_OLIVE_URL"));
			b.setUpiMobileWareHeader(rs.getString("UPI_MOBILEWARE_HEADER"));

			b.setNeftUrl(rs.getString("NEFT_URL"));
			b.setNeftIfscUrl(rs.getString("NEFT_IFSC_URL"));
			b.setRtgsUrl(rs.getString("RTGS_URL"));
			b.setRtgsIfscUrl(rs.getString("RTGS_IFSC_URL"));

			b.setUtrUrl(rs.getString("UTR_URL"));
			b.setAtmUrl(rs.getString("ATM_URL"));


			return b;
		});
		return bankDetails;

	}


}
