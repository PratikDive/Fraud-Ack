//package com.I4C.Dao;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//
//import org.modelmapper.ModelMapper;
//import org.springframework.stereotype.Component;
//
//
//import com.I4C.Dto.AcknowlegementCoreDetailsDto;
//import com.I4C.Entity.AcknowledgmentCoreDetails;
//import com.I4C.Repository.AcknowledgmentRepository;
//
//import lombok.RequiredArgsConstructor;
//
//@Component
//@RequiredArgsConstructor
//public class AcknowledgmentCoreDetailsDao {
//
//	private final ModelMapper modelMapper;
//	private final AcknowledgmentRepository acknowledgmentRepository;
//	List<AcknowledgmentCoreDetails> pendingRequest;
//	
//	
//	
////	@Transactional(propagation = Propagation.REQUIRED,
////			isolation = Isolation.READ_COMMITTED,
////			rollbackFor = Exception.class)
//	public List<AcknowlegementCoreDetailsDto> FetchAcknowledgementsWithIncidentFlagN() {
//		try {
//			pendingRequest = acknowledgmentRepository.findAcknowledgementsWithIncidentFlagN();
//
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
//		List<AcknowlegementCoreDetailsDto> pendingRequestDto = pendingRequest.stream()
//				.map(eachRequest -> modelMapper.map(eachRequest, AcknowlegementCoreDetailsDto.class))
//				.collect(Collectors.toList());
//		return pendingRequestDto;
//	}
//
//}
