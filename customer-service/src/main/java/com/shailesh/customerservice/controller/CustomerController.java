
package com.shailesh.customerservice.controller;

import com.shailesh.customerservice.dto.CustomerRequestDto;
import com.shailesh.customerservice.dto.CustomerResponseDto;
import com.shailesh.customerservice.dto.PolicySummaryDto;
import com.shailesh.customerservice.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public ResponseEntity<CustomerResponseDto> getMyDetails(@AuthenticationPrincipal Jwt jwt) {
        //Jwt represents Spring Security's JWT object containing the token's claims and metadata.
        //claim contains role and email which we have set in Auth service
        //JwtAuthenticationConverter validated JWT into a Spring Security Authentication object, including the principal and authorities.
        //Spring Security makes the authenticated identity available for the current request.
        //@AuthenticationPrincipal retrieves the principal from the current authentication and injects it into Jwt jwt.
        String email = jwt.getClaimAsString("email");

        CustomerResponseDto response = customerService.getMyDetails(email);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<CustomerResponseDto> createCustomer(
            @Valid @RequestBody CustomerRequestDto request,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getClaimAsString("email");
        String username = jwt.getSubject();

        CustomerResponseDto response = customerService.createCustomer(request, email, username);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<CustomerResponseDto> getCustomerById(@PathVariable Long id) {

        CustomerResponseDto response = customerService.getCustomerById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomerResponseDto>> getAllCustomers() {

        List<CustomerResponseDto> customers = customerService.getAllCustomers();

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/policies/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PolicySummaryDto>> getPoliciesByCustomerId(@PathVariable Long customerId, @AuthenticationPrincipal Jwt jwt) {

        List<PolicySummaryDto> policies =
                customerService.getPoliciesByCustomerId(customerId, jwt.getTokenValue());

        return ResponseEntity.ok(policies);
    }
}
