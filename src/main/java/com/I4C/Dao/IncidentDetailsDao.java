package com.I4C.Dao;

import com.I4C.Dto.IncidentDetailsDto;

import java.util.List;

public interface IncidentDetailsDao {
	
	void updateHoldFlagToProcessed(String string, int bankCode);
    void updateStatementFlagToProcessed(String string, int bankCode);
	//void updateValidRRN(List<IncidentDetailsDto> invalidRrNumber, int bankcode);
    void updateRRNValidityStatus(List<IncidentDetailsDto> invalidRrNumber, int bankcode,String status);
}
