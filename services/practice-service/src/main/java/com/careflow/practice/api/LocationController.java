package com.careflow.practice.api;

import com.careflow.practice.application.LocationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    ResponseEntity<LocationResponse> create(@Valid @RequestBody LocationRequest request) {

        LocationResponse response = this.locationService.addLocation(request);
        URI url = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(url).eTag(ETags.format(response.version())).body(response);

    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'BILLING', 'PRACTICE_ADMIN', 'PROVIDER')")
    List<LocationResponse> findAllLocation() {
        return this.locationService.findAllLocation();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'BILLING', 'PRACTICE_ADMIN', 'PROVIDER')")
    ResponseEntity<LocationResponse> getLocationDetail(@PathVariable UUID id) {
        LocationResponse response = this.locationService.getLocationDetail(id);
        return ResponseEntity.ok().eTag(ETags.format(response.version())).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    ResponseEntity<LocationResponse> update(@PathVariable UUID id,
                                                     @RequestHeader(value = "If-Match", required = false) String ifMatch,
                                                     @Valid @RequestBody LocationRequest req) {
        Long expectedVersion = ETags.parseIfMatch(ifMatch);
        LocationResponse response = locationService.updateLocation(id, req, expectedVersion);
        return ResponseEntity.ok() // Returns HTTP 200.
                .eTag(ETags.format(response.version())) // Sets the updated version.
                .body(response);
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        locationService.deactivateLocation(id);
        return ResponseEntity.noContent().build();
    }

}
