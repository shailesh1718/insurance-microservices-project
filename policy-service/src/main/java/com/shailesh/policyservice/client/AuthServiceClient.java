package com.shailesh.policyservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service")
public interface AuthServiceClient {

    @GetMapping("/api/auth/customer/{username}")
    Long getCustomerId(
            @PathVariable("username") String username,
            @RequestHeader("X-Internal-API-Key") String apiKey
    );
}