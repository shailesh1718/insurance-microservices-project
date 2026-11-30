package com.shailesh.policyservice.entity;

import com.shailesh.policyservice.enums.PlanName;
import com.shailesh.policyservice.enums.PremiumPaymentFrequency;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "policies")
@Getter
@Setter
@NoArgsConstructor
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String policyNumber;

    @Column(nullable = false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlanName planName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal sumAssured;

    @Column(nullable = false)
    private Integer policyTerm;

    @Column(nullable = false)
    private Integer premiumPayingTerm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PremiumPaymentFrequency premiumPaymentFrequency;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal premium;
}