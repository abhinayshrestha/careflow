package com.careflow.patient.api;

import com.careflow.common.web.PageResponse;
import com.careflow.patient.application.PatientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FRONT_DESK','PRACTICE_ADMIN')")
    public ResponseEntity<PatientResponse> response(@Valid @RequestBody RegisterPatientRequest request) {
        PatientResponse created = patientService.register(request);
        return ResponseEntity.created(URI.create("/api/patients/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'BILLING', 'PRACTICE_ADMIN', 'PROVIDER')")
    public PatientResponse get(@PathVariable UUID id) {
        return patientService.get(id);
    }

    @PostMapping("/{id}/coverages")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'PRACTICE_ADMIN')")
    public ResponseEntity<CoverageResponse> addCoverage(@PathVariable UUID id,
                                                        @Valid @RequestBody AddCoverageRequest request) {
        CoverageResponse created = patientService.addCoverage(id, request);
        return ResponseEntity.created(URI.create("/api/patients/" + id)).body(created);
    }

    @PostMapping("/{id}/coverages/{coverageId}/end")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'PRACTICE_ADMIN')")
    public CoverageResponse endCoverage(@PathVariable UUID id, @PathVariable UUID coverageId,
                                        @Valid @RequestBody EndCoverageRequest request) {
        return patientService.endCoverage(id, coverageId, request.effectiveTo());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'BILLING', 'PRACTICE_ADMIN', 'PROVIDER')")
    public PageResponse<PatientResponse> list(
            @PageableDefault(size = 20, sort = "lastName", direction = Sort.Direction.ASC) Pageable page) {
        return patientService.list(page);
    }

}
