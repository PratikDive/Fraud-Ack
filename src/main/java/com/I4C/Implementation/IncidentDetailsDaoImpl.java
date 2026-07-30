package com.I4C.Implementation;

import com.I4C.Dto.IncidentDetailsDto;
import com.I4C.utils.ProcessStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.I4C.Dao.IncidentDetailsDao;

import java.util.List;

@Repository
@Slf4j
public class IncidentDetailsDaoImpl implements IncidentDetailsDao {
	
	@Autowired
    private JdbcTemplate jdbcTemplate;
	
	@Override
	public void updateHoldFlagToProcessed(String incidentId, int bankCode) {
	    String tableName = "incident_details_" + bankCode;
	    String sql = "UPDATE " + tableName + " SET hold_flag = ?, status_flag =?  WHERE rrn = ?";
	    jdbcTemplate.update(sql, ProcessStatus.PROCESSED.getCode(),ProcessStatus.PROCESSED.getCode() ,incidentId);
	}


    @Override
    public void updateStatementFlagToProcessed(String rrn, int bankCode) {
    	String tableName = "incident_details_" + bankCode;
	    String sql = "UPDATE " + tableName + " SET statement_flag = ?, status_flag =? WHERE rrn = ?";
        jdbcTemplate.update(sql, ProcessStatus.PROCESSED.getCode(),ProcessStatus.PROCESSED.getCode(), rrn);
    }

//	@Override
//	public void updateValidRRN(List<IncidentDetailsDto> invalidRrNumber, int bankcode) {
//		String tableName = "incident_details_" + bankcode;
//		String sql = "UPDATE " + tableName + " SET validity_flag = ? WHERE rrn = ?";
//
//		jdbcTemplate.batchUpdate(
//				sql,
//				invalidRrNumber,
//				invalidRrNumber.size(),
//				(ps, incident) -> {
//					ps.setString(1, RrnStatus.VALID.getCode());
//					ps.setString(2, incident.getRrn());
//				}
//		);
//	}

	@Override
	public void updateRRNValidityStatus(List<IncidentDetailsDto> invalidRrNumber, int bankcode,String rrnStatus) {


		String tableName = "incident_details_" + bankcode;
		String sql = "UPDATE " + tableName + " SET validity_flag = ?,STATUS_FLAG=?   WHERE rrn = ?";

		jdbcTemplate.batchUpdate(
				sql,
				invalidRrNumber,
				invalidRrNumber.size(),
				(ps, incident) -> {
					ps.setString(1, rrnStatus);
					ps.setString(2, "PROCESSED");
					ps.setString(3, incident.getRrn());
				
				}
		);

log.info("rrn status flag changes to {} for RRN:-{}",rrnStatus,invalidRrNumber);

	}

	@Override
	public void updateFlagToProcessed(String rrn, int bankCode) {
		String tableName = "incident_details_" + bankCode;
		String sql = "UPDATE " + tableName + " SET status_flag =? WHERE rrn = ?";
		jdbcTemplate.update(sql, ProcessStatus.PROCESSED.getCode(), rrn);
	}



}
