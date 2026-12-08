
package com.shailesh.notificationservice.service;

import com.shailesh.notificationservice.dto.PolicyEvent;
import com.shailesh.notificationservice.enums.PolicyEventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationService.class);

    public void processPolicyEvent(PolicyEvent event) {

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
