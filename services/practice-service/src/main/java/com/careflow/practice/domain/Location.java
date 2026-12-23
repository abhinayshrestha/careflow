package com.careflow.practice.domain;

import com.careflow.common.web.error.BusinessRuleException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "location")
public class Location {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;

    @Column(nullable = false)
    private String name;

    @Embedded
    private Address address;

    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LocationStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    protected Location(){}

    public static Location open(String tenantId,String name,Address address,String phone) {
        Location location = new Location();
        location.id = UUID.randomUUID();
        location.tenantId = tenantId;
        location.name = name.trim();
        location.address = address;
        location.phone = phone;
        location.status = LocationStatus.ACTIVE;
        location.createdAt = Instant.now();
        location.updatedAt = Instant.now();
        return location;
    }

    public void update(String name,Address address,String phone) {
        if(this.status == LocationStatus.INACTIVE) {
            throw new BusinessRuleException("Inactive location cannot be updated");
        }
        this.name = name.trim();
        this.address = address;
        this.phone = phone;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        if(this.status == LocationStatus.INACTIVE) {
            throw new BusinessRuleException("Location is already inactive");
        }
        this.status = LocationStatus.INACTIVE;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public LocationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }

}
