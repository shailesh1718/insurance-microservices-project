
package com.shailesh.customerservice.client;

import com.shailesh.customerservice.dto.PolicySummaryDto;
import com.shailesh.customerservice.exception.PolicyServiceUnavailableException;
import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PolicyClient {

    private final PolicyServiceFeignClient policyServiceFeignClient;

    public PolicyClient(PolicyServiceFeignClient policyServiceFeignClient) {
        this.policyServiceFeignClient = policyServiceFeignClient;
    }

    @CircuitBreaker(name = "policyService", fallbackMethod = "getPoliciesFallback")
    @Retry(name = "policyServiceRetry")
    @RateLimiter(name = "policyServiceRateLimiter")
    @Bulkhead(name = "policyServiceBulkhead", type = Bulkhead.Type.SEMAPHORE)

    public List<PolicySummaryDto> getPoliciesByCustomerId(
            Long customerId, String accessToken) {

        try {
            return policyServiceFeignClient.getPoliciesByCustomerId(
                    customerId,
                    "Bearer " + accessToken
            );

        } catch (RetryableException exception) {
            throw new PolicyServiceUnavailableException(
                    "Unable to connect to Policy Service.", exception);

        } catch (FeignException exception) {
            throw new PolicyServiceUnavailableException(
                    "Policy Service returned an HTTP error.", exception);
        }
    }

    public List<PolicySummaryDto> getPoliciesFallback(
            Long customerId, Throwable exception) {
        throw new PolicyServiceUnavailableException(
                "Policy Service is currently unavailable. Please try again later.",
                exception);
    }
}
