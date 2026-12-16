package com.careflow.patient.api;

import com.careflow.common.web.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/session")
public class SessionController {
    private static final Logger logger = LoggerFactory.getLogger(SessionController.class);

    @GetMapping
    public SessionResponse current(JwtAuthenticationToken authentication) {

        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        logger.info("Session requested by {}", authentication.getName());
        return new SessionResponse(
                authentication.getToken().getSubject(),
                authentication.getName(),
                TenantContext.require(),
                roles,
                authentication.getToken().getExpiresAt());
    }

    @GetMapping("/admin-check")
    @PreAuthorize("hasRole('PRACTICE_ADMIN')")
    public Map<String, String> adminCheck() {
        return Map.of("result", "you are a practice admin");
    }

    public record SessionResponse(String userId, String username, String practiceId, List<String> roles,
                                  Instant expiresAt) {
    }


}
