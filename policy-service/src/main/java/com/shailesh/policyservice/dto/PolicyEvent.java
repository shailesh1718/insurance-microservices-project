
package com.shailesh.policyservice.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.shailesh.policyservice.enums.PremiumPaymentFrequency;

public record PolicyEvent(
        String eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        String policyNumber,
        Long customerId,
        String planName,
        BigDecimal premium,
        BigDecimal sumAssured,
        PremiumPaymentFrequency premiumPaymentFrequency
) {
}
