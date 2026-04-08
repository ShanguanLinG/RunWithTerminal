package com.runwithterminal.config;

public final class ConfigValidator {
    public AppConfig validate(AppConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("Configuration must not be null.");
        }
        return config;
    }
}
