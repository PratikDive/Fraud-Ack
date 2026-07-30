package com.I4C.Dao;

import com.I4C.Dto.IncidentDetailsDto;

import java.util.List;

public interface IncidentDetailsDao {
	
	void updateHoldFlagToProcessed(String rrn, int bankCode);
    void updateStatementFlagToProcessed(String rrn, int bankCode);
	//void updateValidRRN(List<IncidentDetailsDto> invalidRrNumber, int bankcode);
    void updateRRNValidityStatus(List<IncidentDetailsDto> invalidRrNumber, int bankcode,String status);
     void updateFlagToProcessed(String rrn, int bankCode);
}
