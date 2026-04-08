package com.runwithterminal.config;

import java.nio.file.Path;

public record ConfigPaths(Path appDirectory, Path configPath) {
    public static ConfigPaths resolveDefault() {
        String appData = System.getenv("APPDATA");
        Path appDirectory = appData != null && !appData.isBlank()
                ? Path.of(appData, "RunWithTerminal")
                : Path.of(System.getProperty("user.home"), ".runwithterminal");

        return new ConfigPaths(
                appDirectory,
                appDirectory.resolve("config.yml")
        );
    }
}
