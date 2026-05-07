package com.carista.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncLogService {

    private static final Logger logger = LoggerFactory.getLogger(AsyncLogService.class);

    @Async("taskExecutor")
    public void logReservation(String userName, String carName, String type, double price) {
        logger.info("[ASYNC | Thread: {}] New {} — User: '{}' | Car: '{}' | Total: ${}",
                Thread.currentThread().getName(),
                type,
                userName,
                carName,
                String.format("%.2f", price));
    }

    @Async("taskExecutor")
    public void logLogin(String email, String role) {
        logger.info("[ASYNC | Thread: {}] Login — Email: '{}' | Role: {}",
                Thread.currentThread().getName(),
                email,
                role);
    }
}
