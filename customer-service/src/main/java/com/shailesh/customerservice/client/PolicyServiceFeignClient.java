package com.shailesh.customerservice.client;

import com.shailesh.customerservice.dto.PolicySummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/*PolicyServiceFeignClient defines the communication contract, Feign implements that contract at runtime,
and PolicyClient remains the layer that applies resilience policies to downstream calls.*/


@FeignClient(name = "policy-service")
public interface PolicyServiceFeignClient {

    @GetMapping("/api/policies/customer/{customerId}")
    List<PolicySummaryDto> getPoliciesByCustomerId(
            @PathVariable("customerId") Long customerId,
            @RequestHeader("Authorization") String authorization
    );
}