package com.careflow.practice.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {

    List<Location> findAllByTenantIdOrderByNameAsc(String tenantId);

    Optional<Location> findByIdAndTenantId(UUID id, String tenantId);

    List<Location> findAllByTenantIdAndIdIn(String tenantId, Collection<UUID> id);

}
