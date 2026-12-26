package com.careflow.practice.application;

import com.careflow.common.web.error.BusinessRuleException;
import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.error.PreconditionFailedException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.practice.api.AssignLocationsRequest;
import com.careflow.practice.api.ProviderResponse;
import com.careflow.practice.api.RegisterProviderRequest;
import com.careflow.practice.api.UpdateProviderRequest;
import com.careflow.practice.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final LocationRepository locationRepository;

    ProviderService(ProviderRepository providerRepository,
                    LocationRepository locationRepository) {
        this.providerRepository = providerRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional
    public ProviderResponse register(RegisterProviderRequest request) {
        Provider provider = Provider.register(
                TenantContext.require(),
                request.npi(),
                request.firstName(),
                request.lastName(),
                request.type(),
                request.taxonomyCode(),
                request.licenseNumber(),
                request.licenseState()
        );
        return ProviderResponse.from(this.providerRepository.saveAndFlush(provider));
    }

    @Transactional(readOnly = true)
    public List<ProviderResponse> list() {
        String tenantId = TenantContext.require();
        return this.providerRepository.findAllByTenantIdOrderByLastNameAscFirstNameAsc(tenantId).stream().map(ProviderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProviderResponse get(UUID id) {
        Provider provider = this.getById(id);
        return ProviderResponse.from(provider);
    }

    @Transactional
    public ProviderResponse update(UUID id, UpdateProviderRequest req, long expectedVersion) {
        Provider provider = getById(id);
        if (!provider.getVersion().equals(expectedVersion)) {
            throw new PreconditionFailedException("Provider version mismatch");
        }
        provider.update(
                req.firstName(),
                req.lastName(),
                req.type(),
                req.taxonomyCode(),
                req.licenseNumber(),
                req.licenseState()
        );
        this.providerRepository.flush();
        return ProviderResponse.from(provider);
    }

    @Transactional
    public void deactivate(UUID id) {
        getById(id).deactivate();
    }

    @Transactional
    public ProviderResponse assignLocations(UUID id, AssignLocationsRequest req, long expectedVersion) {
        Provider provider = getById(id);
        if (!provider.getVersion().equals(expectedVersion)) {
            throw new PreconditionFailedException("Provider version mismatch");
        }
        Set<UUID> ids = req.locationIds();
        if (!ids.isEmpty()) {
            List<Location> locationList = this.locationRepository.findAllByTenantIdAndIdIn(provider.getTenantId(), ids);
            Set<UUID> foundIds = locationList.stream().map(Location::getId).collect(Collectors.toSet());
            Set<UUID> missingIds = new HashSet<>(ids);
            missingIds.removeAll(foundIds);
            if (!missingIds.isEmpty()) {
                throw new BusinessRuleException(
                        "Unknown location(s): " + missingIds);
            }
            Set<UUID> inactiveIds = locationList.stream()
                    .filter(l -> l.getStatus() == LocationStatus.INACTIVE)
                    .map(Location::getId)
                    .collect(Collectors.toSet());
            if (!inactiveIds.isEmpty()) {
                throw new BusinessRuleException(
                        "Inactive location(s): " + inactiveIds);
            }
        }
        provider.assignLocations(ids);
        providerRepository.flush();
        return ProviderResponse.from(provider);
    }

    private Provider getById(UUID id) {
        String tenantId = TenantContext.require();
        return this.providerRepository.findByIdAndTenantId(id, tenantId).orElseThrow(() -> new NotFoundException("Provider", id));
    }


}
