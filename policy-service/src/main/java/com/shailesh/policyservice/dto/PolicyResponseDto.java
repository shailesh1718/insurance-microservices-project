package com.shailesh.policyservice.dto;

import com.shailesh.policyservice.enums.PlanName;
import com.shailesh.policyservice.enums.PremiumPaymentFrequency;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class PolicyResponseDto {

    private Long id;

    private String policyNumber;

    private Long customerId;

    private PlanName planName;

    private BigDecimal sumAssured;

    private Integer policyTerm;

    private Integer premiumPayingTerm;

    private PremiumPaymentFrequency premiumPaymentFrequency;

    private BigDecimal premium;
}