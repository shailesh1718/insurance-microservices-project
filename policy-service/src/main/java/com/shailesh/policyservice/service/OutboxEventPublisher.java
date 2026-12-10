
package com.shailesh.policyservice.service;

import com.shailesh.policyservice.dto.PolicyEvent;
import com.shailesh.policyservice.entity.OutboxEvent;
import com.shailesh.policyservice.enums.OutboxEventStatus;
import com.shailesh.policyservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(OutboxEventPublisher.class);

    private static final String TOPIC = "policy-events";

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, PolicyEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay:5000}")
    public void publishPendingEvents() {

        List<OutboxEvent> pendingEvents = outboxEventRepository.findTop100ByStatusOrderByCreatedAtAsc(OutboxEventStatus.PENDING);

        for (OutboxEvent outboxEvent : pendingEvents) {
            publishEvent(outboxEvent);
        }
    }

    private void publishEvent(OutboxEvent outboxEvent) {

        try {
            PolicyEvent policyEvent = objectMapper.readValue(
                    outboxEvent.getPayload(),
                    PolicyEvent.class
            );

            kafkaTemplate.send(
                    TOPIC,
                    outboxEvent.getAggregateId(),
                    policyEvent
            ).get(10, TimeUnit.SECONDS);
            //The PostgreSQL transaction cannot roll back a message that Kafka has already accepted.
            //Duplicate publishing possible if the Service crashed before changing status to PUBLISHED
            outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
            outboxEvent.setPublishedAt(Instant.now());

            outboxEventRepository.save(outboxEvent);

            logger.info(
                    "Outbox event published successfully. Event ID: {}, Aggregate ID: {}",
                    outboxEvent.getEventId(),
                    outboxEvent.getAggregateId()
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            logger.error(
                    "Outbox publishing interrupted. Event ID: {}",
                    outboxEvent.getEventId(),
                    exception
            );

        } catch (Exception exception) {

            logger.error(
                    "Failed to publish outbox event. Event ID: {}, Aggregate ID: {}. Event remains pending.",
                    outboxEvent.getEventId(),
                    outboxEvent.getAggregateId(),
                    exception
            );
        }
    }
}
