package com.runwithterminal.config;

import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.TerminalWindowMode;
import java.nio.file.Files;
import java.nio.file.Path;

public record AppConfig(
        ClosePolicy defaultClosePolicy,
        Path defaultWorkingDirectory,
        TerminalWindowMode defaultWindowMode,
        Path terminalPath
) {
    public AppConfig {
        defaultClosePolicy = defaultClosePolicy == null ? ClosePolicy.KEEP_OPEN : defaultClosePolicy;
        defaultWorkingDirectory = normalize(defaultWorkingDirectory);
        defaultWindowMode = defaultWindowMode == null ? TerminalWindowMode.EXISTING_WINDOW_TAB : defaultWindowMode;
        terminalPath = normalizeFile(terminalPath, "Terminal path does not exist: ");
    }

    public static AppConfig defaults() {
        return new AppConfig(ClosePolicy.KEEP_OPEN, null, TerminalWindowMode.EXISTING_WINDOW_TAB, null);
    }

    private static Path normalize(Path path) {
        if (path == null) {
            return null;
        }

        Path normalized = path.toAbsolutePath().normalize();
        if (!Files.isDirectory(normalized)) {
            throw new IllegalArgumentException("Default working directory does not exist: " + normalized);
        }
        return normalized;
    }

    private static Path normalizeFile(Path path, String errorPrefix) {
        if (path == null) {
            return null;
        }

        Path normalized = path.toAbsolutePath().normalize();
        if (!Files.isRegularFile(normalized)) {
            throw new IllegalArgumentException(errorPrefix + normalized);
        }
        return normalized;
    }
}
