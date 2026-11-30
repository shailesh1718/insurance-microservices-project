
package com.shailesh.policyservice.dto;

import com.shailesh.policyservice.enums.PlanName;
import com.shailesh.policyservice.enums.PremiumPaymentFrequency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PolicyRequestDto {

    @NotNull(message = "Customer ID is required")
    @Min(value = 1, message = "Customer ID must be positive")
    private Long customerId;

    @NotNull(message = "Plan name is required")
    private PlanName planName;

    @NotNull(message = "Sum assured is required")
    @DecimalMin(
            value = "500000",
            message = "Sum Assured must be at least 5 Lakhs"
    )
    private java.math.BigDecimal sumAssured;

    @NotNull(message = "Policy term is required")
    @Min(value = 5, message = "Policy term must be at least 5 years")
    private Integer policyTerm;

    @NotNull(message = "Premium paying term is required")
    @Min(value = 5, message = "Premium Paying term must be at least 5 years")
    private Integer premiumPayingTerm;

    @NotNull(message = "Premium payment frequency is required")
    private PremiumPaymentFrequency premiumPaymentFrequency;
}
