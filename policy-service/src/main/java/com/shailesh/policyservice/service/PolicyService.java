
package com.shailesh.policyservice.service;

import com.shailesh.policyservice.client.AuthServiceClient;
import com.shailesh.policyservice.client.CustomerClient;
import com.shailesh.policyservice.dto.CustomerResponseDto;
import com.shailesh.policyservice.dto.PolicyEvent;
import com.shailesh.policyservice.dto.PolicyRequestDto;
import com.shailesh.policyservice.dto.PolicyResponseDto;
import com.shailesh.policyservice.entity.Policy;
import com.shailesh.policyservice.enums.PremiumPaymentFrequency;
import com.shailesh.policyservice.exception.PolicyNotFoundException;
import com.shailesh.policyservice.repository.PolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
//ApplicationEventPublisher is a Spring mechanism for publishing events inside the same Spring Boot application. It does not communicate with Kafka directly.
import com.shailesh.policyservice.entity.OutboxEvent;
import com.shailesh.policyservice.enums.OutboxEventStatus;
import com.shailesh.policyservice.repository.OutboxEventRepository;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;



@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final CustomerClient customerClient;
    private final AuthServiceClient authServiceClient;
    private final ApplicationEventPublisher eventPublisher;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Value("${internal.api.key}")
    private String internalApiKey;

    @Transactional
    public PolicyResponseDto createPolicy(PolicyRequestDto request, String username, String accessToken) {

        Long associatedCustomerId =
                authServiceClient.getCustomerId(username, internalApiKey);

        if (!associatedCustomerId.equals(request.getCustomerId())) {
            throw new AccessDeniedException(
                    "You are not authorized to create a policy for this customer");
        }

        // Verify the customer through Customer Service.
        CustomerResponseDto customer =
                customerClient.getCustomerById(request.getCustomerId(), accessToken);

        Policy policy = new Policy();
        policy.setCustomerId(customer.getId());
        policy.setPolicyNumber(generatePolicyNumber());
        policy.setPlanName(request.getPlanName());
        policy.setSumAssured(request.getSumAssured());
        policy.setPolicyTerm(request.getPolicyTerm());

        policy.setPremiumPayingTerm(request.getPremiumPayingTerm());
        policy.setPremiumPaymentFrequency(
                request.getPremiumPaymentFrequency()
        );

        policy.setPremium(
                calculatePremium(
                        request.getSumAssured(),
                        request.getPolicyTerm(),
                        request.getPremiumPayingTerm(),
                        request.getPremiumPaymentFrequency()
                )
        );

        Policy savedPolicy = policyRepository.save(policy);

        UUID eventId = UUID.randomUUID();

        PolicyEvent policyEvent = new PolicyEvent(
                eventId.toString(),
                "POLICY_CREATED",
                2,
                Instant.now(),
                savedPolicy.getPolicyNumber(),
                savedPolicy.getCustomerId(),
                savedPolicy.getPlanName().name(),
                savedPolicy.getPremium(),
                savedPolicy.getSumAssured(),
                savedPolicy.getPremiumPaymentFrequency()
        );

        try {
            OutboxEvent outboxEvent = new OutboxEvent();

            outboxEvent.setEventId(eventId);
            outboxEvent.setAggregateType("POLICY");
            outboxEvent.setAggregateId(savedPolicy.getPolicyNumber());
            outboxEvent.setEventType("POLICY_CREATED");
            outboxEvent.setPayload(objectMapper.writeValueAsString(policyEvent));
            outboxEvent.setStatus(OutboxEventStatus.PENDING);
            outboxEvent.setCreatedAt(Instant.now());

            outboxEventRepository.save(outboxEvent);

        } catch (JacksonException exception) {
            throw new IllegalStateException("Failed to serialize policy event for outbox", exception);
        }

        return mapToResponseDto(savedPolicy);
    }

    @Transactional(readOnly = true)
    public PolicyResponseDto getPolicyById(Long id) {

        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new PolicyNotFoundException(
                        "Policy not found with ID: " + id
                ));

        return mapToResponseDto(policy);
    }

    @Transactional(readOnly = true)
    public List<PolicyResponseDto> getAllPolicies() {

        return policyRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    private BigDecimal calculatePremium(
            BigDecimal sumAssured,
            Integer policyTerm,
            Integer premiumPayingTerm,
            PremiumPaymentFrequency frequency) {

        BigDecimal baseRate = new BigDecimal("0.02");

        BigDecimal termFactor = BigDecimal.ONE
                .add(new BigDecimal(policyTerm - 5)
                        .multiply(new BigDecimal("0.01")));

        BigDecimal paymentTermFactor = BigDecimal.ONE
                .add(new BigDecimal(policyTerm - premiumPayingTerm)
                        .multiply(new BigDecimal("0.005")));

        BigDecimal annualPremium = sumAssured
                .multiply(baseRate)
                .multiply(termFactor)
                .multiply(paymentTermFactor);

        BigDecimal frequencyFactor = switch (frequency) {
            case ANNUAL -> BigDecimal.ONE;
            case HALF_YEARLY -> new BigDecimal("0.51");
            case QUARTERLY -> new BigDecimal("0.26");
            case MONTHLY -> new BigDecimal("0.087");
        };

        return annualPremium
                .multiply(frequencyFactor)
                .divide(getPaymentsPerYear(frequency), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal getPaymentsPerYear(PremiumPaymentFrequency frequency) {
        return switch (frequency) {
            case ANNUAL -> BigDecimal.ONE;
            case HALF_YEARLY -> new BigDecimal("2");
            case QUARTERLY -> new BigDecimal("4");
            case MONTHLY -> new BigDecimal("12");
        };
    }

    private String generatePolicyNumber() {

        return "POL-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    private PolicyResponseDto mapToResponseDto(Policy policy) {
        PolicyResponseDto response = new PolicyResponseDto();

        response.setId(policy.getId());
        response.setPolicyNumber(policy.getPolicyNumber());
        response.setCustomerId(policy.getCustomerId());
        response.setPlanName(policy.getPlanName());
        response.setSumAssured(policy.getSumAssured());
        response.setPolicyTerm(policy.getPolicyTerm());
        response.setPremiumPayingTerm(policy.getPremiumPayingTerm());
        response.setPremiumPaymentFrequency(
                policy.getPremiumPaymentFrequency()
        );
        response.setPremium(policy.getPremium());

        return response;
    }

    @Transactional(readOnly = true)
    public List<PolicyResponseDto> getPoliciesByCustomerId(Long id) {
        return policyRepository.findByCustomerId(id)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<PolicyResponseDto> getMyPolicies(String username) {

        Long customerId = authServiceClient.getCustomerId(username, internalApiKey);

        List<Policy> policies = policyRepository.findByCustomerId(customerId);

        return policies.stream().map(this::mapToResponseDto).toList();
    }
}
