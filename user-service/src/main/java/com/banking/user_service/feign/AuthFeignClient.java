package com.banking.user_service.feign;

import com.banking.user_service.dto.AuthUserRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="auth-service",configuration = FeignClientConfig.class)
public interface AuthFeignClient {

    @PostMapping("/auth/register")
    String registerUser(@RequestBody AuthUserRequest request);
}
