
package com.shailesh.policyservice.controller;

import com.shailesh.policyservice.dto.PolicyRequestDto;
import com.shailesh.policyservice.dto.PolicyResponseDto;
import com.shailesh.policyservice.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<PolicyResponseDto> createPolicy(
            @Valid @RequestBody PolicyRequestDto request,
            @AuthenticationPrincipal Jwt jwt) {

        String username = jwt.getSubject();

        PolicyResponseDto response =
                policyService.createPolicy(request, jwt.getSubject(), jwt.getTokenValue());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<PolicyResponseDto> getPolicyById(
            @PathVariable Long id) {

        PolicyResponseDto response = policyService.getPolicyById(id);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<PolicyResponseDto>> getAllPolicies() {

        List<PolicyResponseDto> policies = policyService.getAllPolicies();

        return ResponseEntity.ok(policies);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/customer/{customerId}")
    public List<PolicyResponseDto> getPoliciesByCustomerId(@PathVariable Long customerId) {
        /*try {
            Thread.sleep(5000); // Temporary 2-second delay for Bulk head implementation
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Request interrupted", exception);
        }*/
        return policyService.getPoliciesByCustomerId(customerId);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public ResponseEntity<List<PolicyResponseDto>> getMyPolicies(@AuthenticationPrincipal Jwt jwt) {

        String username = jwt.getSubject();

        List<PolicyResponseDto> policies = policyService.getMyPolicies(username);

        return ResponseEntity.ok(policies);
    }
}
