package com.careflow.practice.api;

import com.careflow.practice.application.ProviderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    private final ProviderService providerService;

    ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    ResponseEntity<ProviderResponse> register(@Valid @RequestBody RegisterProviderRequest request) {
        ProviderResponse response = this.providerService.register(request);
        URI url = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(url).eTag(ETags.format(response.version())).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'BILLING', 'PRACTICE_ADMIN', 'PROVIDER')")
    List<ProviderResponse> list() {
        return this.providerService.list();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'BILLING', 'PRACTICE_ADMIN', 'PROVIDER')")
    ResponseEntity<ProviderResponse> get(@PathVariable UUID id) {
        ProviderResponse providerResponse = this.providerService.get(id);
        return ResponseEntity.ok().eTag(ETags.format(providerResponse.version())).body(providerResponse);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    ResponseEntity<ProviderResponse> update(@PathVariable UUID id,
                                            @Valid @RequestBody UpdateProviderRequest request,
                                            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        long expectedVersion = ETags.parseIfMatch(ifMatch);
        ProviderResponse response = this.providerService.update(id, request, expectedVersion);
        return ResponseEntity.ok().eTag(ETags.format(response.version())).body(response);
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        providerService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/locations")
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    public ResponseEntity<ProviderResponse> assignLocations(@Valid @RequestBody AssignLocationsRequest request,
                                                            @RequestHeader(value = "If-Match", required = false) String ifMatch,
                                                            @PathVariable UUID id) {
        long expectedVersion = ETags.parseIfMatch(ifMatch);
        ProviderResponse response = this.providerService.assignLocations(id, request, expectedVersion);
        return ResponseEntity.ok().eTag(ETags.format(response.version())).body(response);
    }

}
