
package com.shailesh.policyservice.client;

import com.shailesh.policyservice.dto.CustomerResponseDto;
import com.shailesh.policyservice.exception.CustomerNotFoundException;
import com.shailesh.policyservice.exception.CustomerServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class CustomerClient {

    private final RestClient customerRestClient;

    public CustomerResponseDto getCustomerById(Long customerId, String accessToken) {

        try {
            CustomerResponseDto customer = customerRestClient.get()
                    .uri("/api/customers/{id}", customerId)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(CustomerResponseDto.class);

            if (customer == null) {
                throw new CustomerServiceException("Customer Service returned an empty response", null);
            }

            return customer;

        } catch (HttpClientErrorException.NotFound exception) {
            throw new CustomerNotFoundException("Customer not found with ID: " + customerId);

        } catch (RestClientException exception) {
            throw new CustomerServiceException("Unable to communicate with Customer Service", exception);
        }
    }
}
