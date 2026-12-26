package com.careflow.practice.api;

import com.careflow.practice.domain.Provider;
import com.careflow.practice.domain.ProviderStatus;
import com.careflow.practice.domain.ProviderType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProviderResponse(
        UUID id,
        String npi,
        String firstName,
        String lastName,
        ProviderType type,
        String taxonomyCode,
        String licenseNumber,
        String licenseState,
        ProviderStatus status,
        Instant createdAt,
        Instant updatedAt,
        Long version,
        List<UUID> locations
) {

    public static ProviderResponse from(Provider provider) {
        return new ProviderResponse(
                provider.getId(),
                provider.getNpi(),
                provider.getFirstName(),
                provider.getLastName(),
                provider.getProviderType(),
                provider.getTaxonomyCode(),
                provider.getLicenseNumber(),
                provider.getLicenseState(),
                provider.getStatus(),
                provider.getCreatedAt(),
                provider.getUpdatedAt(),
                provider.getVersion(),
                provider.getLocationIds().stream().sorted().toList()
        );
    }

}
