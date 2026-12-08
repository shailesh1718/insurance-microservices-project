
package com.shailesh.notificationservice.consumer;

import com.shailesh.notificationservice.dto.PolicyEvent;
import com.shailesh.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PolicyEventConsumer {

    private final NotificationService notificationService;

    public PolicyEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    //The topic identifies which messages you want to consume; the consumer group identifies which group of consumers you belong to.
    //on retry the below method gets triggered
    @KafkaListener(topics = "policy-events", groupId = "${spring.kafka.consumer.group-id}")
    public void consumePolicyEvent(PolicyEvent event) {

        notificationService.processPolicyEvent(event);
    }
}
