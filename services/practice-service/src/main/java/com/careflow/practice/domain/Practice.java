package com.careflow.practice.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.ZoneId;

@Entity
@Table(name = "practice")
public class Practice {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(name = "tax_id", nullable = false)
    private String taxId;

    @Column(name = "time_zone", nullable = false)
    private String timeZone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PracticeStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    protected Practice() {
    }

    public static Practice onBoard(String id, String name, String taxId, ZoneId timeZone) {
        Practice practice = new Practice();
        practice.id = id;
        practice.name = name;
        practice.taxId = taxId;
        practice.timeZone = timeZone.getId();
        practice.createdAt = Instant.now();
        practice.status = PracticeStatus.ACTIVE;
        return practice;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTaxId() {
        return taxId;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public PracticeStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
