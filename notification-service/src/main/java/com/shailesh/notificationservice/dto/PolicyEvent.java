package com.shailesh.notificationservice.dto;

import com.shailesh.notificationservice.enums.PolicyEventType;
import com.shailesh.notificationservice.enums.PremiumPaymentFrequency;

import java.math.BigDecimal;
import java.time.Instant;

public record PolicyEvent(
        String eventId,
        PolicyEventType eventType,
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