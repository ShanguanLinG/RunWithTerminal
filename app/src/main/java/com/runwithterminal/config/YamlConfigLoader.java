package com.runwithterminal.config;

import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.TerminalWindowMode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class YamlConfigLoader {
    private final ConfigValidator configValidator;

    public YamlConfigLoader(ConfigValidator configValidator) {
        this.configValidator = configValidator;
    }

    public void writeDefault(Path configPath) {
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, render(AppConfig.defaults()), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create default config file: " + configPath, exception);
        }
    }

    public AppConfig load(Path configPath) {
        List<String> lines;
        try {
            lines = Files.readAllLines(configPath, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read config file: " + configPath, exception);
        }

        boolean defaultsSectionSeen = false;
        String closePolicyValue = null;
        String workingDirectoryValue = null;
        String windowModeValue = null;
        String terminalPathValue = null;

        for (String rawLine : lines) {
            String trimmed = rawLine.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }

            int indent = rawLine.indexOf(trimmed);
            if (indent == 0) {
                if (!"defaults:".equals(trimmed)) {
                    throw new IllegalArgumentException("Only the defaults root node is supported.");
                }
                defaultsSectionSeen = true;
                continue;
            }

            if (!defaultsSectionSeen) {
                throw new IllegalArgumentException("The defaults section must be declared before nested values.");
            }

            if (trimmed.startsWith("closePolicy:")) {
                closePolicyValue = readValue(trimmed, "closePolicy");
                continue;
            }

            if (trimmed.startsWith("workingDirectory:")) {
                workingDirectoryValue = readValue(trimmed, "workingDirectory");
                continue;
            }

            if (trimmed.startsWith("windowMode:")) {
                windowModeValue = readValue(trimmed, "windowMode");
                continue;
            }

            if (trimmed.startsWith("terminalPath:")) {
                terminalPathValue = readValue(trimmed, "terminalPath");
                continue;
            }

            throw new IllegalArgumentException("Unknown config entry: " + trimmed);
        }

        ClosePolicy closePolicy;
        if (closePolicyValue == null) {
            closePolicy = ClosePolicy.KEEP_OPEN;
        } else {
            String rawClosePolicy = closePolicyValue;
            closePolicy = ClosePolicy.fromName(rawClosePolicy)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid closePolicy: " + rawClosePolicy));
        }
        Path workingDirectory = workingDirectoryValue == null || workingDirectoryValue.equalsIgnoreCase("null")
                ? null
                : Path.of(workingDirectoryValue);
        TerminalWindowMode windowMode;
        if (windowModeValue == null) {
            windowMode = TerminalWindowMode.EXISTING_WINDOW_TAB;
        } else {
            String rawWindowMode = windowModeValue;
            windowMode = TerminalWindowMode.fromName(rawWindowMode)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid windowMode: " + rawWindowMode));
        }
        Path terminalPath = terminalPathValue == null || terminalPathValue.equalsIgnoreCase("null")
                ? null
                : Path.of(terminalPathValue);

        return new AppConfig(closePolicy, workingDirectory, windowMode, terminalPath);
    }

    public String render(AppConfig config) {
        String workingDirectory = config.defaultWorkingDirectory() == null
                ? "null"
                : config.defaultWorkingDirectory().toString();
        String terminalPath = config.terminalPath() == null
                ? "null"
                : config.terminalPath().toString();

        return """
                # RunWithTerminal configuration file
                # defaults: applied when a value is not overridden on the command line.
                defaults:
                  # closePolicy: tab behavior after the command finishes.
                  # keep-open: keep the terminal tab open so output stays visible.
                  # auto-close: close the terminal tab when the command exits.
                  closePolicy: %s
                  # workingDirectory: default working directory for launched commands.
                  # Use an absolute path such as C:\\projects\\demo.
                  # Use null to keep the caller's current working directory.
                  workingDirectory: %s
                  # windowMode: how Windows Terminal should open the command.
                  # existing-window-tab: prefer a new tab in an existing window.
                  # new-window: always open a new window.
                  windowMode: %s
                  # terminalPath: custom path to wt.exe.
                  # Use null to let RunWithTerminal auto-detect Windows Terminal.
                  terminalPath: %s
                """.formatted(
                config.defaultClosePolicy().cliName(),
                workingDirectory,
                config.defaultWindowMode().cliName(),
                terminalPath
        );
    }

    private String readValue(String line, String key) {
        String value = line.substring((key + ":").length()).trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(key + " must not be empty.");
        }
        return value;
    }
}
