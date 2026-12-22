package com.payflow.accountservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserGateway {

    private final UserClient userClient;

    @Retry(name = "userService")
    @CircuitBreaker(name = "userService")
    public void checkUser(Long userId) {
        log.info("Calling user-service for user {}", userId);
        userClient.getUserById(userId);
    }
}