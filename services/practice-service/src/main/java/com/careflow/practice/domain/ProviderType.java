package com.careflow.practice.domain;

public enum ProviderType {

    DENTIST("122"),
    HYGIENIST("124Q");

    private final String taxonomyPrefix;

    ProviderType(String taxonomyPrefix) {
        this.taxonomyPrefix = taxonomyPrefix;
    }

    boolean accepts(String taxonomyCode) {
        return taxonomyCode.startsWith(taxonomyPrefix);
    }

}
