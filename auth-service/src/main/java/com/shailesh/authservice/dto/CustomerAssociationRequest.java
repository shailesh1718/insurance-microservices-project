package com.shailesh.authservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerAssociationRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotNull(message = "Customer ID is required")
    private Long customerId;
}