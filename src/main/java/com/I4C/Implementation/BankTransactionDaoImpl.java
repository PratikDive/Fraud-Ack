package com.I4C.Implementation;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import com.I4C.Dto.BankCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import com.I4C.Dao.BankTransactionDao;
import com.I4C.Dto.BankTransaction;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class BankTransactionDaoImpl implements BankTransactionDao {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private BankCode code;

	@Override
	public void insertTransaction(BankTransaction entity, int bankCode) {
		String tableName = "bank_transactions_" + bankCode;
		jdbcTemplate.update("INSERT INTO " + tableName
				+ " (acknowledgement_no, job_id, root_rrn_transaction_id, rrn_transaction_id, txn_type_id, txn_type, status_code, transaction_datetime, amount, disputed_amount, remarks, root_effective_balance, root_account_number, root_bankid, ifsc_code, root_ifsc_code, phone_number, email, pan_number, payee_bank, payee_bank_code, payee_account_number, last_updated_time, type, cbs_custnum) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
				entity.getAcknowledgementNo(), entity.getJobId(), entity.getRootRrnTransactionId(),
				entity.getRrnTransactionId(), entity.getTxnTypeId(), entity.getTxnType(), entity.getStatusCode(),
				entity.getTransactionDatetime() != null ? Timestamp.valueOf(entity.getTransactionDatetime()) : LocalDateTime.now(),
				entity.getAmount(), entity.getDisputedAmount(), entity.getRemarks(), entity.getRootEffectiveBalance(),
				entity.getRootAccountNumber(), code.getCode(), entity.getIfscCode(), entity.getRootIfscCode(),
				entity.getPhoneNumber(), entity.getEmail(), entity.getPanNumber(), entity.getPayeeBank(),
				entity.getPayeeBankCode(), entity.getPayeeAccountNumber(), entity.getLastUpdatedTime(),
				entity.getType(), entity.getCbsCustNum());
	}

	@Override
	public List<BankTransaction> getBankTransactionData(String ackNo, String jobId) {
//
//
//
//		String sql = "select * from"+ tableName +" where acknowledgement_no =? and job_id =?";
//	List<BankTransaction>data = jdbcTemplate.query(sql, (rs, rowNum) -> {
//		BankTransaction dto = new BankTransaction();
//		        dto.setAcknowledgementNo(rs.getString("acknowledgement_no"));
//		        dto.setJobId(rs.getString("job_id"));
//		        dto.setRrnTransactionId(rs.getString("rrn_transaction_id"));
//		        dto.setRootRrnTransactionId(rs.getString("root_rrn_transaction_id"));
//		        dto.setTxnTypeId(rs.getInt("txn_type_id"));
//		        dto.setTxnType(rs.getString("txn_type"));
//		        dto.setStatusCode(rs.getString("status_code"));
//		        dto.setTransactionDatetime(rs.getTimestamp("transaction_datetime").toLocalDateTime());
//		        dto.setWithdrawalDate(rs.getTimestamp("withdrawal_date") != null ? rs.getTimestamp("withdrawal_date").toLocalDateTime() : null);
//		        dto.setAmount(rs.getBigDecimal("amount"));
//		        dto.setDisputedAmount(rs.getBigDecimal("disputed_amount"));
//		        dto.setRootEffectiveBalance(rs.getBigDecimal("root_effective_balance"));
//
//		        // Account & Bank Info
//		        dto.setPayeeBank(rs.getString("payee_bank"));
//		        dto.setPayeeBankCode(rs.getInt("payee_bank_code"));
//		        dto.setPayeeAccountNumber(rs.getString("payee_account_number"));
//		        dto.setRootAccountNumber(rs.getString("root_account_number"));
//		        dto.setRootBankId(rs.getInt("root_bank_id"));
//		        dto.setIfscCode(rs.getString("ifsc_code"));
//		        dto.setRootIfscCode(rs.getString("root_ifsc_code"));
//
//		        // Customer Info
//		        dto.setPhoneNumber(rs.getString("phone_number"));
//		        dto.setEmail(rs.getString("email"));
//		        dto.setPanNumber(rs.getString("pan_number"));
//
//		        // ATM Specific
//		        dto.setAtmId(rs.getString("atm_id"));
//		        dto.setPlaceOfAtm(rs.getString("place_of_atm"));
//		        dto.setAtmOfBank(rs.getString("atm_of_bank"));
//
//		        // POS Specific
//		        dto.setMid(rs.getString("mid"));
//		        dto.setTid(rs.getString("tid"));
//		        dto.setApprovalCode(rs.getString("approval_code"));
//		        dto.setMerchantName(rs.getString("merchant_name"));
//		        dto.setPosTransactionId(rs.getString("pos_transaction_id"));
//
//		        // Cheque Specific
//		        dto.setChequeNo(rs.getString("cheque_no"));
//		        dto.setWithdrawalLocation(rs.getString("withdrawal_location"));
//		        dto.setManagerName(rs.getString("manager_name"));
//		        dto.setManagerNumber(rs.getString("manager_number"));
//
//		        // AEPS Specific
//		        dto.setAepsRrnTransactionId(rs.getString("aeps_rrn_transaction_id"));
//
//		        // General
//		        dto.setRemarks(rs.getString("remarks"));
//		        dto.setType(rs.getString("type"));
//		        dto.setLastUpdatedTime(rs.getTimestamp("last_updated_time") != null ? rs.getTimestamp("last_updated_time").toLocalDateTime() : null);
//
//		        return dto;
//		    }, ackNo, jobId); // parameters passed here
//	return data;
		return null;
	}

	@Override
	public void insertExceptionTransaction(List<BankTransaction> exceptionRecords, int bankCode) {
		String tableName = "bank_transactions_" + bankCode;

		String sql = "INSERT INTO " + tableName
				+ " (acknowledgement_no, job_id, root_rrn_transaction_id, root_bankid, amount, transaction_datetime, disputed_amount, remarks, status_code,txn_type, last_updated_time, root_account_number) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		int[][] batchUpdate = jdbcTemplate.batchUpdate(sql, exceptionRecords, exceptionRecords.size(),
				(ps, bankTransaction) -> {
					ps.setString(1, bankTransaction.getAcknowledgementNo());
					ps.setString(2, bankTransaction.getJobId());
					ps.setString(3, bankTransaction.getRootRrnTransactionId());
					ps.setInt(4, bankTransaction.getRootBankId());
					ps.setBigDecimal(5, bankTransaction.getAmount());
//					ps.setObject(6, bankTransaction.getTransactionDatetime());
					ps.setTimestamp(6, bankTransaction.getTransactionDatetime() != null
							? Timestamp.valueOf(bankTransaction.getTransactionDatetime())
							: null);
					ps.setBigDecimal(7, bankTransaction.getDisputedAmount());
					ps.setString(8, bankTransaction.getRemarks());
					ps.setString(9, bankTransaction.getStatusCode());
					ps.setString(10, "Exception");
					ps.setTimestamp(11, java.sql.Timestamp.valueOf(LocalDateTime.now()));
					ps.setString(12, bankTransaction.getRootAccountNumber());

				}

		);
		BankTransaction first = exceptionRecords.getFirst();
		log.error("Error Record has been stored in {} for Acknowelegement No {}", tableName, first.getAcknowledgementNo());
		
		//log.error("ACKNOWELEGEMENT NO {} CONTAIN INVAILD Data ",first.getAcknowledgementNo(),first.getPayeeAccountNumber());

	}
	
	
	public void saveErrorTransaction(BankTransaction txn, int bankCode) {
		String tableName = "bank_transactions_" + bankCode;
		
        String sql = "INSERT INTO " + tableName +
                "(acknowledgement_no, job_id, root_rrn_transaction_id, root_bankid, " +
                "root_account_number, amount, transaction_datetime, disputed_amount, " +
                "remarks, status_code, last_updated_time,txn_type, type) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?)";

        jdbcTemplate.update(sql,
                txn.getAcknowledgementNo(),
                txn.getJobId(),
                txn.getRootRrnTransactionId(),
                code.getCode(),
                txn.getRootAccountNumber(),
                txn.getAmount(),
                txn.getTransactionDatetime() != null ? Timestamp.valueOf(txn.getTransactionDatetime()) : null,
                txn.getDisputedAmount(),
                txn.getRemarks(),
                txn.getStatusCode(),
                txn.getLastUpdatedTime(),
                txn.getTxnType(),
				txn.getType()
        );
    }

//	@Override
//	public int areAllProcessed(String ackNo ,int bankcode) {
//
//		String tableName = "incident_details_" + bankcode;
//
//	    String sql = "SELECT COUNT(*)  from " + tableName  +
//                " WHERE ACKNOWLEDGEMENT_NO = ? " +
//                "AND STATUS_FLAG <> 'PROCESSED'";
//	   return jdbcTemplate.queryForObject(sql, Integer.class, ackNo);
//
//	}

	@Override
	public int areAllProcessed(String ackNo, int bankcode) {

		String tableName = "incident_details_" + bankcode;

		String sql = "SELECT COUNT(*) FROM " + tableName +
				" WHERE JOB_ID = ? " +
				"AND STATUS_FLAG <> 'PROCESSED'";

		return jdbcTemplate.queryForObject(sql, Integer.class, ackNo);
	}


//	@Override
//	public void updateHoldFlagToProcessed(String acknowledgementNo, int bankCode) {
//		String tableName = "bank_transactions_" + bankCode;
//		String sql = "UPDATE " + tableName + " SET response_flag = ? WHERE acknowledgement_no = ?";
//		jdbcTemplate.update(sql, "P", acknowledgementNo);
//	}
}
