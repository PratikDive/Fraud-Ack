package com.I4C.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.I4C.Service.OrchestrationService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MainScheduler {
	
	final private OrchestrationService orchestrationService;
	
	@Scheduled(fixedRate = 30000)
	public void peformTask() throws Exception {
		orchestrationService.executeTask();
}
}
