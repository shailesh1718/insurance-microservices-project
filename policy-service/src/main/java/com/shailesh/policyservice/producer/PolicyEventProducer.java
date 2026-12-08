
package com.shailesh.policyservice.producer;

import com.shailesh.policyservice.dto.PolicyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class PolicyEventProducer {

    private static final Logger logger =
            LoggerFactory.getLogger(PolicyEventProducer.class);

    private static final String TOPIC = "policy-events";

    private final KafkaTemplate<String, PolicyEvent> kafkaTemplate;

    public PolicyEventProducer(KafkaTemplate<String, PolicyEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPolicyEvent(PolicyEvent event) {

        CompletableFuture<SendResult<String, PolicyEvent>> future =
                kafkaTemplate.send(TOPIC, event.policyNumber(), event);

        future.whenComplete((result, exception) -> {

            if (exception == null) {
                logger.info(
                        "Policy event published successfully. Event ID: {}, Policy Number: {}, Partition: {}, Offset: {}",
                        event.eventId(),
                        event.policyNumber(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            } else {
                logger.error(
                        "Failed to publish policy event. Event ID: {}, Policy Number: {}",
                        event.eventId(),
                        event.policyNumber(),
                        exception
                );
            }
        });
    }
}
