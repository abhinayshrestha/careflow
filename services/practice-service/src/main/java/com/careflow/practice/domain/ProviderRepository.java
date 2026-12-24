package com.careflow.practice.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProviderRepository extends JpaRepository<Provider, UUID> {

    List<Provider> findAllByTenantIdOrderByLastNameAscFirstNameAsc(String tenantId);

    Optional<Provider> findByIdAndTenantId(UUID id, String tenantId);

}
