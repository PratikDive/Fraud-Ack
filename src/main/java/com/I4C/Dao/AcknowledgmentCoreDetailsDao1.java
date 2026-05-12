package com.I4C.Dao;

import java.util.List;

import com.I4C.Dto.AcknowlegementCoreDetailsDto;


public interface AcknowledgmentCoreDetailsDao1 {

	
	List<AcknowlegementCoreDetailsDto> FetchPendingAcknowlegement(int bankCode);
	int updateHoldFlagIfAllProcessed(String acknowledgementNo, int bankCode);
    int updateStatementFlagIfAllProcessed(String acknowledgementNo, int bankCode);
	void updateResponseFlagToPending(String acknowledgementNo, int bankCode, String accountNumber);
}
