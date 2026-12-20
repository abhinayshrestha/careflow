package com.careflow.common.web.tenant;

import java.util.Optional;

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

}
