package com.banking.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

                .route("auth-service", r -> r
                        .path("/auth/**")
                        .uri("lb://auth-service"))

                .route("user-service", r -> r
                        .path("/user/**")
                        .uri("lb://user-service"))

                .route("account-service", r -> r
                        .path("/accounts/**")
                        .uri("lb://account-service"))

                .route("transaction-service", r -> r
                        .path("/transactions/**")
                        .uri("lb://transaction-service"))

                .build();
    }
}
