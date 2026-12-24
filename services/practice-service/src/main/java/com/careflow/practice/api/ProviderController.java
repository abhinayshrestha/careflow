package com.careflow.practice.api;

import com.careflow.practice.application.ProviderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.net.URL;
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
    ResponseEntity<ProviderResponse> register(@Valid @RequestBody RegisterProviderRequest request) {
        ProviderResponse response = this.providerService.register(request);
        URI url = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(url).eTag(ETags.format(response.version())).body(response);
    }

    @GetMapping
    List<ProviderResponse> list() {
        return this.providerService.list();
    }

    @GetMapping("{id}")
    ResponseEntity<ProviderResponse> get(@PathVariable UUID id) {
        ProviderResponse providerResponse = this.providerService.get(id);
        return ResponseEntity.ok().eTag(ETags.format(providerResponse.version())).body(providerResponse);
    }

}
