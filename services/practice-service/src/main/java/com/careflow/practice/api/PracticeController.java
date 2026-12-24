package com.careflow.practice.api;

import com.careflow.practice.application.PracticeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/practices")
public class PracticeController {

    private final PracticeService practiceService;

    PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('FRONT_DESK', 'BILLING', 'PRACTICE_ADMIN', 'PROVIDER')")
    PracticeResponse getCurrent() {
        return this.practiceService.getCurrent();
    }

}
