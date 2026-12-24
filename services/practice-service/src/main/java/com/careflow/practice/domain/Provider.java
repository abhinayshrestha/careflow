package com.careflow.practice.domain;

import com.careflow.common.web.error.BusinessRuleException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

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

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    protected Provider() {
    }

    public static Provider register(String tenantId, String npi, String firstName, String lastName, ProviderType type, String taxonomyCode, String licenseNumber, String licenseState) {
        if(requireMatchingTaxonomy(type, taxonomyCode)) {
            throw new BusinessRuleException("Mismatch provide_type and taxonomy_code");
        }
        Provider provider = new Provider();
        provider.id = UUID.randomUUID();
        provider.tenantId = tenantId;
        provider.npi = npi;
        provider.firstName = firstName;
        provider.lastName = lastName;
        provider.providerType = type;
        provider.taxonomyCode = taxonomyCode;
        provider.licenseNumber = licenseNumber;
        provider.licenseState = licenseState;
        provider.createdAt = Instant.now();
        provider.updatedAt = Instant.now();
        return provider;
    }

    public void update(String firstName,String lastName,ProviderType type,String taxonomyCode,String licenseNumber,String licenseState) {
        if(this.status == ProviderStatus.INACTIVE) {
            throw new BusinessRuleException("Inactive provider cannot be updated");
        }
        if(requireMatchingTaxonomy(type, taxonomyCode)) {
            throw new BusinessRuleException("Mismatch provide_type and taxonomy_code");
        }
        this.firstName = firstName;
        this.lastName = lastName;
        this.providerType = type;
        this.taxonomyCode = taxonomyCode;
        this.licenseState = licenseState;
        this.licenseNumber = licenseNumber;
    }

    private static boolean requireMatchingTaxonomy(ProviderType type, String taxonomyCode) {
        return type.accepts(taxonomyCode);
    }

    public void deactivate() {
        if(this.status == ProviderStatus.INACTIVE) {
            throw new BusinessRuleException("Provider is already inactive.");
        }
        this.status = ProviderStatus.INACTIVE;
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
