package com.runwithterminal.config;

import java.nio.file.Files;

public final class ConfigurationService {
    private final ConfigPaths paths;
    private final YamlConfigLoader yamlConfigLoader;

    public ConfigurationService() {
        this(
                ConfigPaths.resolveDefault(),
                new YamlConfigLoader(new ConfigValidator())
        );
    }

    ConfigurationService(
            ConfigPaths paths,
            YamlConfigLoader yamlConfigLoader
    ) {
        this.paths = paths;
        this.yamlConfigLoader = yamlConfigLoader;
    }

    public AppConfig loadActiveConfig() {
        ensureConfigFileExists();
        return yamlConfigLoader.load(paths.configPath());
    }

    public AppConfig reload() {
        ensureConfigFileExists();
        return yamlConfigLoader.load(paths.configPath());
    }

    public ConfigPaths paths() {
        return paths;
    }

    public String render(AppConfig config) {
        return yamlConfigLoader.render(config);
    }

    private boolean ensureConfigFileExists() {
        if (Files.exists(paths.configPath())) {
            return false;
        }

        yamlConfigLoader.writeDefault(paths.configPath());
        return true;
    }
}
