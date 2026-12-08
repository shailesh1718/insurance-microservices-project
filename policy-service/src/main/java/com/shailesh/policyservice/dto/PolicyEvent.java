
package com.shailesh.policyservice.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PolicyEvent(
        String eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        String policyNumber,
        Long customerId,
        String planName,
        BigDecimal premium,
        BigDecimal sumAssured
) {
}

