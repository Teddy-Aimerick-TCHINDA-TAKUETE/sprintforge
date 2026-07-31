package com.sprintforge.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Active le traitement asynchrone Spring ({@code @Async}, utilise par
 * {@code NotificationService}) et definit un pool de threads dedie plutot que
 * de laisser Spring utiliser son executeur par defaut (peu adapte a la production).
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean
    public TaskExecutor notificationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("sprintforge-notif-");
        executor.initialize();
        return executor;
    }
}
