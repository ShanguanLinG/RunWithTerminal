package com.runwithterminal.model;

import java.util.Arrays;
import java.util.Optional;

public enum TerminalWindowMode {
    EXISTING_WINDOW_TAB("existing-window-tab", "0"),
    NEW_WINDOW("new-window", "new");

    private final String cliName;
    private final String windowTarget;

    TerminalWindowMode(String cliName, String windowTarget) {
        this.cliName = cliName;
        this.windowTarget = windowTarget;
    }

    public String cliName() {
        return cliName;
    }

    public String windowTarget() {
        return windowTarget;
    }

    public static Optional<TerminalWindowMode> fromName(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return Optional.empty();
        }

        return Arrays.stream(values())
                .filter(mode -> mode.name().equalsIgnoreCase(rawValue.trim())
                        || mode.cliName.equalsIgnoreCase(rawValue.trim()))
                .findFirst();
    }
}
