package com.hmbrandt.notification.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AsyncConfig.class);

    @Override
    @Bean(name = "taskExecutor")
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Hilos mínimos activos permanentemente
        executor.setCorePoolSize(2);

        // Hilos máximos permitidos en picos de carga
        executor.setMaxPoolSize(5);

        // Capacidad de la cola para tareas en espera
        executor.setQueueCapacity(350);

        // Prefijo para identificar los hilos en los logs
        executor.setThreadNamePrefix("EmailAsync-");

        executor.initialize();
        return executor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (throwable, method, params) -> {
            log.error("Uncaught exception in asynchronous method '{}': {}",
                    method.getName(), throwable.getMessage(), throwable);
        };
    }
}
