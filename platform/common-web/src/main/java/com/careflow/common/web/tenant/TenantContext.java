package com.careflow.common.web.tenant;

import org.slf4j.MDC;

import java.util.Optional;
import java.util.function.Supplier;

public class TenantContext {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static String require() {
        String tenantId = CURRENT.get();
        if (tenantId == null) throw new IllegalStateException("No tenant in context");
        return tenantId;
    }

    public static Optional<String> current() {
        return Optional.ofNullable(CURRENT.get());
    }

    public static void set(String tenantId) {
        CURRENT.set(tenantId);
    }

    public static void clear() {
        CURRENT.remove();
    }

    public static <T> T callAs(String tenantId, Supplier<T> work) {
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("tenantId must not be blank");
        }
        String previousTenant = CURRENT.get();
        String previousLogTenant = MDC.get(TenantFilter.MDC_KEY);
        CURRENT.set(previousTenant);
        MDC.put(TenantFilter.MDC_KEY, previousLogTenant);
        try {
            return work.get();
        } finally {
            restore(previousTenant, previousLogTenant);
        }
    }

    private static void restore(String previousTenant, String previousLogTenant) {
        if (previousTenant == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(previousTenant);
        }
        if (previousLogTenant == null) {
            MDC.remove(TenantFilter.MDC_KEY);
        } else {
            MDC.put(TenantFilter.MDC_KEY, previousLogTenant);
        }

    }

}
