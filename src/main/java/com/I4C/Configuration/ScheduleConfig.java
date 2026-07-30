package com.I4C.Configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import com.I4C.exception.GlobalSchedulerExceptionHandler;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class ScheduleConfig implements SchedulingConfigurer {

    private final GlobalSchedulerExceptionHandler errorHandler;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("task-schedular-");
        //scheduler.setErrorHandler(errorHandler);
        scheduler.initialize();
        taskRegistrar.setTaskScheduler(scheduler);

    }

}
