package com.careflow.practice.api;

import com.careflow.practice.application.PracticeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/platform/practices")
public class PlatformPracticeController {

    private final PracticeService practiceService;

    PlatformPracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PLATFORM_SUPPORT')")
    ResponseEntity<PracticeResponse> onboard(@Valid @RequestBody OnboardPracticeRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.practiceService.onboard(body));
    }

}
