
package com.shailesh.authservice.controller;

import com.shailesh.authservice.dto.RegistrationRequest;
import com.shailesh.authservice.dto.RegistrationResponse;
import com.shailesh.authservice.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> registerUser(@Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response = registrationService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
