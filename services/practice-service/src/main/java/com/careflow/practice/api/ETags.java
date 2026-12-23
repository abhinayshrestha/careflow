package com.careflow.practice.api;

import com.careflow.common.web.error.PreconditionFailedException;
import com.careflow.common.web.error.PreconditionRequiredException;

public class ETags {

    private ETags() {
    }

    public static String format(long version) {
        return "\"" + version + "\"";
    }

    public static long parseIfMatch(String header) {
        if (header == null) {
            throw new PreconditionRequiredException("If-Match header is required");
        }
        String value = header.trim();
        if (!value.matches("\"[0-9]+\"")) {
            throw new PreconditionFailedException("Invalid If-Match header");
        }
        try {
            return Long.parseLong(value.substring(1, value.length() - 1));
        } catch (NumberFormatException e) {
            throw new PreconditionFailedException("Invalid version number");
        }
    }

}
