package com.careflow.practice.api;

import com.careflow.common.web.error.PreconditionFailedException;
import com.careflow.common.web.error.PreconditionRequiredException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

class ETags {
    private static final Pattern IF_MATCH = Pattern.compile("^\"?([0-9]{1,18})\"?$");

    private ETags() {
    }

    static String format(long version) {
        return "\"" + version + "\"";
    }


    static long parseIfMatch(String header) {
        if (header == null || header.isBlank()) {
            throw new PreconditionRequiredException("If-Match header is required");
        }
        Matcher matcher = IF_MATCH.matcher(header.trim());
        if (!matcher.matches()) {
            throw new PreconditionFailedException("Invalid If-Match header");
        }
        return Long.parseLong(matcher.group(1));
    }

}
