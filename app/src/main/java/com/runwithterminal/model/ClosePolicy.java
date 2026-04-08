package com.runwithterminal.model;

import java.util.Arrays;
import java.util.Optional;

public enum ClosePolicy {
    KEEP_OPEN("keep-open"),
    AUTO_CLOSE("auto-close");

    private final String cliName;

    ClosePolicy(String cliName) {
        this.cliName = cliName;
    }

    public String cliName() {
        return cliName;
    }

    public static Optional<ClosePolicy> fromName(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return Optional.empty();
        }

        return Arrays.stream(values())
                .filter(policy -> policy.name().equalsIgnoreCase(rawValue.trim())
                        || policy.cliName.equalsIgnoreCase(rawValue.trim()))
                .findFirst();
    }
}
