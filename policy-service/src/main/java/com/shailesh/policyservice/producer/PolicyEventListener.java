package com.shailesh.policyservice.producer;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import com.shailesh.policyservice.dto.PolicyEvent;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PolicyEventListener {

    private final PolicyEventProducer policyEventProducer;

    public PolicyEventListener(PolicyEventProducer policyEventProducer) {
        this.policyEventProducer = policyEventProducer;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePolicyEvent(PolicyEvent event) {
        policyEventProducer.publishPolicyEvent(event);
    }

}