package com.shailesh.customerservice.client;

import com.shailesh.customerservice.dto.CustomerAssociationRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service")
public interface AuthServiceClient {

    @PutMapping("/api/auth/customer-association")
    void associateCustomer(@RequestBody CustomerAssociationRequestDto request,
                           @RequestHeader("X-Internal-API-Key") String apiKey);

}