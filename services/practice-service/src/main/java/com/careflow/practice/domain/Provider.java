package com.careflow.practice.domain;

import com.careflow.common.web.error.BusinessRuleException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "provider")
public class Provider {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;

    @Column(name = "npi", nullable = false, updatable = false)
    private String npi;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false)
    private ProviderType providerType;

    @Column(name = "license_number", nullable = false)
    private String licenseNumber;

    @Column(name = "license_state", nullable = false)
    private String licenseState;

    @Column(name = "taxonomy_code", nullable = false)
    private String taxonomyCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProviderStatus status;

    @ElementCollection
    @CollectionTable(
            name = "provider_location",
            joinColumns = @JoinColumn(name = "provider_id")
    )
    @Column(name = "location_id", nullable = false)
    private Set<UUID> locationIds = new HashSet<>();

    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    protected Provider() {
    }

    public static Provider register(String tenantId, String npi, String firstName, String lastName, ProviderType type, String taxonomyCode, String licenseNumber, String licenseState) {
        if (!matchesTaxonomy(type, taxonomyCode)) {
            throw new BusinessRuleException(
                    "Taxonomy code " + taxonomyCode + " does not match provider type " + type);
        }
        Provider provider = new Provider();
        provider.id = UUID.randomUUID();
        provider.tenantId = tenantId;
        provider.npi = npi;
        provider.firstName = firstName.trim();
        provider.lastName = lastName.trim();
        provider.providerType = type;
        provider.taxonomyCode = taxonomyCode;
        provider.licenseNumber = licenseNumber;
        provider.status = ProviderStatus.ACTIVE;
        provider.licenseState = licenseState;
        provider.createdAt = Instant.now();
        provider.updatedAt = Instant.now();
        return provider;
    }

    public void update(String firstName, String lastName, ProviderType type, String taxonomyCode, String licenseNumber, String licenseState) {
        if (this.status == ProviderStatus.INACTIVE) {
            throw new BusinessRuleException("Inactive provider cannot be updated");
        }
        if (!matchesTaxonomy(type, taxonomyCode)) {
            throw new BusinessRuleException(
                    "Taxonomy code " + taxonomyCode + " does not match provider type " + type);
        }
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.providerType = type;
        this.taxonomyCode = taxonomyCode;
        this.licenseState = licenseState;
        this.licenseNumber = licenseNumber;
        this.updatedAt = Instant.now();
    }

    private static boolean matchesTaxonomy(ProviderType type, String taxonomyCode) {
        return type.accepts(taxonomyCode);
    }

    public void deactivate() {
        if (this.status == ProviderStatus.INACTIVE) {
            throw new BusinessRuleException("Provider is already inactive.");
        }
        this.status = ProviderStatus.INACTIVE;
        this.updatedAt = Instant.now();
    }

    public void assignLocations(Set<UUID> ids) {
        if(this.status == ProviderStatus.INACTIVE){
            throw new BusinessRuleException("Provider is already inactive.");
        }
        this.locationIds.retainAll(ids);
        this.locationIds.addAll(ids);
        this.updatedAt = Instant.now();
    }

    public Set<UUID> getLocationIds() {
        return Collections.unmodifiableSet(this.locationIds);
    }

    public UUID getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getNpi() {
        return npi;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public ProviderType getProviderType() {
        return providerType;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getLicenseState() {
        return licenseState;
    }

    public String getTaxonomyCode() {
        return taxonomyCode;
    }

    public ProviderStatus getStatus() {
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
