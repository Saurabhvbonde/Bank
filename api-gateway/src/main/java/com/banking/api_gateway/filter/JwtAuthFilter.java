package com.banking.api_gateway.filter;

import com.banking.api_gateway.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // 🔥 Swagger + Auth bypass (correct)
        if (path.startsWith("/auth")) {

            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        try {
            // 🔥 STEP 1: validate FIRST
            jwtUtil.validateToken(token);

            // 🔥 STEP 2: extract AFTER validation
            String role = jwtUtil.extractRole(token);
            String email = jwtUtil.extractUsername(token);

            // 🔥 STEP 3: CLEAN request before adding headers (IMPORTANT for 431)
            ServerHttpRequest cleanedRequest = exchange.getRequest()
                    .mutate()
                    .headers(h -> {
                        h.remove("X-User-Email");
                        h.remove("X-User-Role");
//                        h.remove("Authorization");
                    })
                    .build();

            // 🔥 STEP 4: add fresh headers
            ServerHttpRequest modifiedRequest = cleanedRequest.mutate()
                    .header("X-User-Email", email)
                    .header("X-User-Role", role)
                    .build();

            ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(modifiedRequest)
                    .build();

            return chain.filter(modifiedExchange);

        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }
}