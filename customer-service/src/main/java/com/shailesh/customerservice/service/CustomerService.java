
package com.shailesh.customerservice.service;

import com.shailesh.customerservice.client.AuthServiceClient;
import com.shailesh.customerservice.client.PolicyClient;
import com.shailesh.customerservice.dto.CustomerAssociationRequestDto;
import com.shailesh.customerservice.dto.CustomerRequestDto;
import com.shailesh.customerservice.dto.CustomerResponseDto;
import com.shailesh.customerservice.dto.PolicySummaryDto;
import com.shailesh.customerservice.entity.Customer;
import com.shailesh.customerservice.exception.CustomerNotFoundException;
import com.shailesh.customerservice.exception.DuplicateEmailException;
import com.shailesh.customerservice.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.shailesh.customerservice.client.AuthServiceClient;
import com.shailesh.customerservice.dto.CustomerAssociationRequestDto;
import org.springframework.beans.factory.annotation.Value;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PolicyClient policyClient;
    private final AuthServiceClient authServiceClient;

    @Value("${internal.api.key}")
    private String internalApiKey;

    public CustomerResponseDto getMyDetails(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerNotFoundException("Customer profile not found for email: " + email));

        return new CustomerResponseDto(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getDateOfBirth(),
                customer.getGender(),
                customer.getMobile()
        );
    }

    @Transactional
    public CustomerResponseDto createCustomer(CustomerRequestDto request, String email, String username) {

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(email);

        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setGender(request.getGender());
        customer.setMobile(request.getMobile());

        // Save customer and obtain generated ID
        Customer savedCustomer = customerRepository.save(customer);

        // Prepare customer association request dto
        CustomerAssociationRequestDto associationRequest =
                new CustomerAssociationRequestDto(
                        username,
                        savedCustomer.getId()
                );

        // Associate customer with the registered user
        authServiceClient.associateCustomer(
                associationRequest,
                internalApiKey
        );

        return new CustomerResponseDto(
                savedCustomer.getId(),
                savedCustomer.getFirstName(),
                savedCustomer.getLastName(),
                savedCustomer.getEmail(),
                savedCustomer.getDateOfBirth(),
                savedCustomer.getGender(),
                savedCustomer.getMobile()
        );
    }

    @Transactional(readOnly = true)
    public CustomerResponseDto getCustomerById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with ID: " + id
                ));

        return mapToResponseDto(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    private CustomerResponseDto mapToResponseDto(Customer customer) {

        return new CustomerResponseDto(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getDateOfBirth(),
                customer.getGender(),
                customer.getMobile()
        );
    }


    @Transactional(readOnly = true)
    public List<PolicySummaryDto> getPoliciesByCustomerId(
            Long customerId, String accessToken) {

        customerRepository.findById(customerId).orElseThrow(() ->
                new CustomerNotFoundException(
                        "Customer not found with ID: " + customerId));

        return policyClient.getPoliciesByCustomerId(
                customerId, accessToken);
    }

}
