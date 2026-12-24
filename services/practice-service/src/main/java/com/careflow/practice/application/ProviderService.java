package com.careflow.practice.application;

import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.practice.api.ProviderResponse;
import com.careflow.practice.api.RegisterProviderRequest;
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
        return ProviderResponse.from(this.providerRepository.save(provider));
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

    private Provider getById(UUID id) {
        String tenantId = TenantContext.require();
        return this.providerRepository.findByIdAndTenantId(id, tenantId).orElseThrow(() -> new NotFoundException("Provider", id));
    }


}
