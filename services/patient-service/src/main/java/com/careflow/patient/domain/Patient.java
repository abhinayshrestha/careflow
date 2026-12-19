package com.careflow.patient.domain;

import com.careflow.common.web.error.BusinessRuleException;
import com.careflow.common.web.error.NotFoundException;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "patient")
public class Patient {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "patient")
    @OrderBy("priority ASC, effectiveFrom DESC")
    private List<Coverage> coverages = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    protected Patient() {
    }

    public static Patient register(String tenantId, String firstName, String lastName, LocalDate dateOfBirth) {
        Patient patient = new Patient();
        patient.id = UUID.randomUUID();
        patient.tenantId = tenantId;
        patient.firstName = firstName;
        patient.lastName = lastName;
        patient.dateOfBirth = dateOfBirth;
        patient.createdAt = Instant.now();
        return patient;
    }

    public Coverage addCoverage(String payerId, String memberId, String groupNumber,
                                CoveragePriority priority, RelationshipToSubscriber relationshipToSubscriber, Subscriber subscriber,
                                LocalDate effectiveFrom, LocalDate effectiveTo) {
        boolean overlapping = coverages.stream().anyMatch(existing -> existing.overlaps(priority, effectiveFrom, effectiveTo));
        if (overlapping) {
            throw new BusinessRuleException("Patient already has " + priority + " coverage in that period");
        }
        Coverage coverage = new Coverage(this, payerId, memberId, groupNumber, priority, relationshipToSubscriber, subscriber, effectiveFrom, effectiveTo);
        coverages.add(coverage);
        return coverage;
    }

    public Coverage endCoverage(UUID coverageId, LocalDate endDate) {
        Coverage coverage = coverages.stream()
                .filter(existing -> existing.getId().equals(coverageId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Coverage", coverageId));
        coverage.end(endDate);
        return coverage;
    }

    public List<Coverage> getCoverages() {
        return Collections.unmodifiableList(coverages);
    }


    public UUID getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
