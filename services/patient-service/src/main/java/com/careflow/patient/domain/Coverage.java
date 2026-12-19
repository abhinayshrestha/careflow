package com.careflow.patient.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.careflow.common.web.error.BusinessRuleException;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "coverage")
public class Coverage {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, updatable = false)
    private Patient patient;

    @Column(name = "payer_id", nullable = false)
    private String payerId;

    @Column(name = "member_id", nullable = false)
    private String memberId;

    @Column(name = "group_number")
    private String groupNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private CoveragePriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "relationship_to_subscriber", nullable = false)
    private RelationshipToSubscriber relationshipToSubscriber;

    @Embedded
    private Subscriber subscriber;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    protected Coverage() {
    }

    Coverage(Patient patient, String payerId, String memberId, String groupNumber, CoveragePriority priority,
             RelationshipToSubscriber relationshipToSubscriber, Subscriber subscriber,
             LocalDate effectiveFrom, LocalDate effectiveTo) {
        if (effectiveTo != null && effectiveTo.isBefore(effectiveFrom)) {
            throw new BusinessRuleException("effectiveTo must not be before effectiveFrom");
        }
        if (relationshipToSubscriber != RelationshipToSubscriber.SELF && subscriber == null) {
            throw new BusinessRuleException("Subscriber details are required when the patient is not the plan holder");
        }
        this.id = UUID.randomUUID();
        this.patient = patient;
        this.tenantId = patient.getTenantId();
        this.payerId = payerId;
        this.memberId = memberId;
        this.groupNumber = groupNumber;
        this.priority = priority;
        this.relationshipToSubscriber = relationshipToSubscriber;
        this.subscriber = relationshipToSubscriber == RelationshipToSubscriber.SELF ? null : subscriber;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.createdAt = Instant.now();
    }

    public boolean overlaps(CoveragePriority otherPriority, LocalDate otherFrom, LocalDate otherTo) {
        if (priority != otherPriority) {
            return false;
        }
        LocalDate thisEnd = effectiveTo == null ? LocalDate.MAX : effectiveTo;
        LocalDate otherEnd = otherTo == null ? LocalDate.MAX : otherTo;
        return !effectiveFrom.isAfter(otherEnd) && !otherFrom.isAfter(thisEnd);
    }

    void end(LocalDate endDate) {
        if (endDate.isBefore(effectiveFrom)) {
            throw new BusinessRuleException("End date must not be before effectiveFrom");
        }
        if (effectiveTo != null && !endDate.isBefore(effectiveTo)) {
            throw new BusinessRuleException("Coverage already ends on " + effectiveTo);
        }
        this.effectiveTo = endDate;
    }

    public UUID getId() { return id; }
    public String getPayerId() { return payerId; }
    public String getMemberId() { return memberId; }
    public String getGroupNumber() { return groupNumber; }
    public CoveragePriority getPriority() { return priority; }
    public RelationshipToSubscriber getRelationshipToSubscriber() { return relationshipToSubscriber; }
    public Subscriber getSubscriber() { return subscriber; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public LocalDate getEffectiveTo() { return effectiveTo; }
}