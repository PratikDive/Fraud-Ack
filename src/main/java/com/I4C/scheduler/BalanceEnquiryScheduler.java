package com.I4C.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

import com.I4C.Dto.BalanceEnquiryApiResponseDto;
import com.I4C.Service.BalanceEnquiryService;

import lombok.RequiredArgsConstructor;

//@Component
//@RequiredArgsConstructor
//public class BalanceEnquiryScheduler {
//	private final BalanceEnquiryService balanceEnquiryService;
//	
//	
//	
//	@Scheduled(fixedRate = 3000)
//	public void balanceEnquiry() {
//		
//		BalanceEnquiryApiResponse balance = balanceEnquiryService.getBalance();
//		
//		
//	}
//
//}
