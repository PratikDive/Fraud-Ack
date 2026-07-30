package com.I4C.Implementation;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.I4C.utils.ProcessStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.I4C.Dao.AcknowledgmentCoreDetailsDao1;
import com.I4C.Dto.AcknowlegementCoreDetailsDto;
import com.I4C.Dto.IncidentDetailsDto;
@Slf4j
@Repository
public class AcknowlegementDetailsDaoImpl implements AcknowledgmentCoreDetailsDao1 {
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	public List<AcknowlegementCoreDetailsDto> FetchPendingAcknowlegement(int bankCode) {

		String ackCoreDetails = "ack_core_details_" + bankCode;
		String incidentsDetails = "incident_details_" + bankCode;

		String sql = String.format("""
				SELECT
				    a.id,
				    a.acknowledgement_no,
				    a.sub_category,
				    a.requestor,
				    a.mode_of_payment,
				    a.payer_bank,
				    a.payer_bank_code,
				    a.payer_mobile_number,
				    a.payer_account_number,
				    a.state,
				    a.district,
				    a.transaction_type,
				    a.transaction_amount,
				    a.transaction_date,
				    a.remarks,
				    a.created_at,
				    a.error_response_code,
				    a.error_message,
				    a.response_flag,
				    a.job_id,
				    a.wallet,
				    a.hold_flag,
				    a.statement_flag,

				    b.id                AS incident_id,
				    b.amount,
				    b.cardlength,
				    b.disputed_amount,
				    b.first6digit,
				    b.last4digit,
				    b.layer,
				    b.rrn,
				    b.transaction_date  AS incident_transaction_date,
				    b.transaction_time,
				    b.ack_id            AS incident_ack_id,
				    b.created_at        AS incident_created_at,
				    b.transaction_datetime,
				    b.acknowledgement_no AS incident_ack_no
				FROM %s a
				LEFT JOIN %s b
				  ON  a.job_id = b.job_id
				WHERE a.response_flag = 'UNPROCESSED'
				AND a.created_at >= NOW() - INTERVAL 4 HOUR
				""", ackCoreDetails, incidentsDetails);
		return jdbcTemplate.query(sql, rs -> {
			Map<Long, AcknowlegementCoreDetailsDto> ackMap = new HashMap<>();

			while (rs.next()) {
				Long ackId = rs.getLong("id");

				// Create or reuse acknowledgement
				AcknowlegementCoreDetailsDto ack = ackMap.computeIfAbsent(ackId, id -> {
					AcknowlegementCoreDetailsDto dto = new AcknowlegementCoreDetailsDto();
					dto.setId(id);
					try {
						dto.setAcknowledgementNo(rs.getString("acknowledgement_no"));
                        dto.setJobId(rs.getString("job_id"));
						dto.setSubCategory(rs.getString("sub_category"));
						dto.setRequestor(rs.getString("requestor"));
						dto.setModeOfPayment(rs.getString("mode_of_payment"));
						dto.setPayerBank(rs.getString("payer_bank"));
						dto.setPayerBankCode(rs.getInt("payer_bank_code"));
						dto.setPayerMobileNumber(rs.getString("payer_mobile_number"));
						dto.setPayerAccountNumber(rs.getString("payer_account_number"));
						dto.setState(rs.getString("state"));
						dto.setDistrict(rs.getString("district"));
						dto.setTransactionType(rs.getString("transaction_type"));
						dto.setTransactionAmount(rs.getDouble("transaction_amount"));
						dto.setTransactionDate(rs.getTimestamp("transaction_date"));
						dto.setRemarks(rs.getString("remarks"));
						dto.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
						dto.setErrorResponseCode(rs.getString("error_response_code"));
						dto.setErrorMessage(rs.getString("error_message"));
						dto.setResponseFlag(rs.getString("response_flag").charAt(0));
						dto.setWallet(rs.getString("wallet"));
						dto.setHoldFlag(rs.getString("hold_flag"));
						dto.setStatementFlag(rs.getString("statement_flag"));
						dto.setIncidents(new ArrayList<>());

					} catch (SQLException e) {

						e.printStackTrace();
					}
					return dto;
				});

				// Add incident if present
				Long incidentId = rs.getLong("incident_id");
				if (incidentId != 0) {
					IncidentDetailsDto incident = new IncidentDetailsDto();
					incident.setId(incidentId);
					incident.setAmount(rs.getDouble("amount"));
					incident.setCardlength(rs.getInt("cardlength"));
					incident.setDisputedAmount(rs.getDouble("disputed_amount"));
					incident.setFirst6digit(rs.getString("first6digit"));
					incident.setLast4digit(rs.getString("last4digit"));
					incident.setLayer(rs.getInt("layer"));
					incident.setRrn(rs.getString("rrn"));
					incident.setTransactionDate(rs.getString("incident_transaction_date"));
					incident.setTransactionTime(rs.getString("transaction_time"));
					incident.setAckId(rs.getLong("incident_ack_id"));
		//			incident.setCreatedAt(rs.getTimestamp("incident_created_at").toLocalDateTime());

				//	incident.setJobId(rs.getString("incident_job_id"));
				
				incident.setTransactionDatetime(rs.getTimestamp("transaction_datetime").toLocalDateTime());
				
					incident.setAcknowledgementNo(rs.getString("incident_ack_no"));
					ack.getIncidents().add(incident);
				}
			}

			return new ArrayList<>(ackMap.values());
		});
	}

	public int updateHoldFlagIfAllProcessed(String acknowledgementNo, int bankCode) {
	    String ackTable = "ack_core_details_" + bankCode;
	    String incidentTable = "incident_details_" + bankCode;

	    String sql = """
	        UPDATE %s
	        SET hold_flag = ?
	        WHERE acknowledgement_no = ?
	          AND NOT EXISTS (
	            SELECT 1 FROM %s
	            WHERE acknowledgement_no = ? AND hold_flag = ?
	          )
	        """.formatted(ackTable, incidentTable);

	   return jdbcTemplate.update(sql,ProcessStatus.PROCESSED.getCode() ,acknowledgementNo, acknowledgementNo, ProcessStatus.UNPROCESSED.getCode());
	}

	public int updateStatementFlagIfAllProcessed(String acknowledgementNo, int bankCode) {
	    String ackTable = "ack_core_details_" + bankCode;
	    String incidentTable = "incident_details_" + bankCode;

	    String sql = """
		        UPDATE %s
		        SET statement_flag = ?
		        WHERE acknowledgement_no = ?
		          AND NOT EXISTS (
		            SELECT 1 FROM %s
		            WHERE acknowledgement_no = ? AND hold_flag = ?
		          )
		        """.formatted(ackTable, incidentTable);

	   return jdbcTemplate.update(sql,ProcessStatus.PROCESSED.getCode() ,acknowledgementNo, acknowledgementNo, ProcessStatus.UNPROCESSED.getCode());
	}

	@Override
	public void updateResponseFlagToPending(String acknowledgementNo, int bankCode, String accountNumber) {
		String tableName = "ack_core_details_" + bankCode;
		String sql = "UPDATE " + tableName + " SET response_flag = ?, ACK_PROCESSED_TIME = ? WHERE acknowledgement_no = ?";
		jdbcTemplate.update(sql, ProcessStatus.PENDING.getCode(), LocalDateTime.now() ,acknowledgementNo);

		log.info("Updated Response flag to PENDING in {} Bank for accountNumber : {}",tableName,accountNumber);
	}


}