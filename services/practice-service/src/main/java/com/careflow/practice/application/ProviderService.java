package com.careflow.practice.application;

import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.error.PreconditionFailedException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.practice.api.ProviderResponse;
import com.careflow.practice.api.RegisterProviderRequest;
import com.careflow.practice.api.UpdateProviderRequest;
import com.careflow.practice.domain.Provider;
import com.careflow.practice.domain.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProviderService {

    private final ProviderRepository providerRepository;

    ProviderService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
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
        if(!provider.getVersion().equals(expectedVersion)) {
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

    private Provider getById(UUID id) {
        String tenantId = TenantContext.require();
        return this.providerRepository.findByIdAndTenantId(id, tenantId).orElseThrow(() -> new NotFoundException("Provider", id));
    }


}
