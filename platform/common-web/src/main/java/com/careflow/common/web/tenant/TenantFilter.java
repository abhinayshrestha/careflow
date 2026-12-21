package com.careflow.common.web.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class TenantFilter extends OncePerRequestFilter {

    public static final String MDC_KEY = "tenantId";
    private static final String CLAIM = "practices";
    private static final String PREFIX = "/practices/";

    @Override
    public void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            chain.doFilter(request, response);
            return;
        }
        List<String> groups = jwtAuthentication.getToken().getClaimAsStringList(CLAIM);
        List<String> practices = groups == null ? List.of() : groups.stream()
                .filter(group -> group.startsWith(PREFIX))
                .map(group -> group.substring(PREFIX.length()))
                .toList();

        boolean platformRequest = request.getRequestURI().startsWith("/api/platform/");
        boolean platformSupport = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_PLATFORM_SUPPORT".equals(authority.getAuthority()));

        if (platformRequest && platformSupport) {
            chain.doFilter(request, response);
            return;
        }

        if (practices.size() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "User must belong to exactly one practice");
            return;
        }

        String tenantId = practices.getFirst();
        TenantContext.set(tenantId);
        MDC.put(MDC_KEY, tenantId);
        try {
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
            MDC.remove(MDC_KEY);
        }

    }
}
