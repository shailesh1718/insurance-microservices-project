
package com.shailesh.notificationservice.service;

import com.shailesh.notificationservice.dto.PolicyEvent;
import com.shailesh.notificationservice.enums.PolicyEventType;
import com.shailesh.notificationservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class NotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationService.class);

    private final ProcessedEventRepository processedEventRepository;

    public NotificationService(
            ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public void processPolicyEvent(PolicyEvent event) {

        // Atomically claim the event by inserting its ID.
        int inserted = processedEventRepository.insertIfNotExists(
                event.eventId(),
                event.eventType().name(),
                Instant.now()
        );

        // If the event ID already exists, skip processing.
        if (inserted == 0) {
            logger.info(
                    "Duplicate event detected. Skipping processing. Event ID: {}",
                    event.eventId()
            );
            return;
        }

        // Process the event based on its type.
        if (event.eventType() == PolicyEventType.POLICY_CREATED) {
            sendPolicyCreatedNotification(event);
        } else {
            logger.info(
                    "Received policy event of type {} for policy {}. No notification handler implemented yet.",
                    event.eventType(),
                    event.policyNumber()
            );
        }
    }

    private void sendPolicyCreatedNotification(PolicyEvent event) {

        logger.info("========================================");
        logger.info("SIMULATED POLICY CREATION NOTIFICATION");
        logger.info("Event ID       : {}", event.eventId());
        logger.info("Policy Number  : {}", event.policyNumber());
        logger.info("Customer ID    : {}", event.customerId());
        logger.info("Plan Name      : {}", event.planName());
        logger.info("Premium        : {}", event.premium());
        logger.info("Sum Assured    : {}", event.sumAssured());
        logger.info("========================================");
    }
}
