
package com.shailesh.authservice.controller;

import com.shailesh.authservice.dto.CustomerAssociationRequest;
import com.shailesh.authservice.dto.LoginRequest;
import com.shailesh.authservice.dto.LoginResponse;
import com.shailesh.authservice.service.AuthenticationService;
import com.shailesh.authservice.service.CustomerAssociationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;
    private final CustomerAssociationService customerAssociationService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        LoginResponse response = authenticationService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{username}")
    public ResponseEntity<Long> getCustomerId(@PathVariable String username) {

        Long customerId = customerAssociationService.getCustomerId(username);

        return ResponseEntity.ok(customerId);
    }

    @PutMapping("/customer-association")
    public ResponseEntity<Void> associateCustomer(
            @Valid @RequestBody CustomerAssociationRequest request) {

        customerAssociationService.associateCustomer(request);

        return ResponseEntity.noContent().build();
    }
}
