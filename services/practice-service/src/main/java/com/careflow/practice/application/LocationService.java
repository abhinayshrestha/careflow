package com.careflow.practice.application;

import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.error.PreconditionFailedException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.practice.api.LocationRequest;
import com.careflow.practice.api.LocationResponse;
import com.careflow.practice.domain.Address;
import com.careflow.practice.domain.Location;
import com.careflow.practice.domain.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LocationService {

    private final LocationRepository locationRepository;

    LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Transactional
    public LocationResponse addLocation(LocationRequest request) {
        Address address = new Address(
                request.address().line1(),
                request.address().line2(),
                request.address().city(),
                request.address().state(),
                request.address().zip()
        );
        Location location = Location.open(
                TenantContext.require(),
                request.name(),
                address,
                request.phone()
        );
        Location resp = locationRepository.saveAndFlush(location);
        return LocationResponse.from(resp);
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> findAllLocation() {
        return this.locationRepository.findAllByTenantIdOrderByNameAsc(TenantContext.require())
                .stream()
                .map(LocationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public LocationResponse getLocationDetail(UUID id) {
        Location location = findById(id);
        return LocationResponse.from(location);
    }

    @Transactional
    public LocationResponse updateLocation(UUID id, LocationRequest req, long expectedVersion) {
        Location location = findById(id);
        System.out.println(location.getVersion()+ "   " +expectedVersion);
        if(!location.getVersion().equals(expectedVersion)) {
            throw new PreconditionFailedException("Location version mismatch");
        }
        Address address = new Address( // Constructs the updated address.
                req.address().line1(),
                req.address().line2(),
                req.address().city(),
                req.address().state(),
                req.address().zip()
        );

        location.update(req.name(), address, req.phone());
        locationRepository.flush();
        return LocationResponse.from(location);
    }



    Location findById(UUID id) {
        String tenantId = TenantContext.require();
        return this.locationRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NotFoundException("Location", id));
    }

    @Transactional
    public void deactivateLocation(UUID id) {
        Location location = findById(id);
        location.deactivate();
    }

}
