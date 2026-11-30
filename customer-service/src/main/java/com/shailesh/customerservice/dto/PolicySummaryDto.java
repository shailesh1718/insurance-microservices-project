package com.shailesh.customerservice.dto;

import java.math.BigDecimal;

public record PolicySummaryDto(
        Long id,
        String policyNumber,
        String planName,
        BigDecimal sumAssured,
        Integer policyTerm
) {
}