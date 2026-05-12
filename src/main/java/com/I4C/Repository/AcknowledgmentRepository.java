package com.I4C.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.I4C.Entity.AcknowledgmentCoreDetails;

public interface AcknowledgmentRepository extends JpaRepository<AcknowledgmentCoreDetails, Long> {
	
//	@Query(value ="SELECT a.* FROM ACKNOWLEDGMENT_CORE_DETAILS a JOIN FETCH  incident_details i on a.acknowledgement_no =i.ack_id  WHERE a.response_flag = 'N'", nativeQuery = true)
//	List<AcknowledgmentCoreDetails> findAcknowledgementsWithIncidentFlagN();

	@Query("SELECT DISTINCT a FROM AcknowledgmentCoreDetails a " +
		       "JOIN FETCH a.incidents " +
		       "WHERE a.responseFlag = 'N'")
	List<AcknowledgmentCoreDetails> findAcknowledgementsWithIncidentFlagN();
}
