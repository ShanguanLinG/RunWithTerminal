package com.runwithterminal.model;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public record LaunchRequest(
        List<String> commandTokens,
        Path workingDirectory,
        ClosePolicy closePolicy,
        TerminalWindowMode windowMode,
        Path terminalPath
) {
    public LaunchRequest {
        commandTokens = commandTokens == null ? List.of() : List.copyOf(commandTokens);
        closePolicy = closePolicy == null ? ClosePolicy.KEEP_OPEN : closePolicy;
        windowMode = windowMode == null ? TerminalWindowMode.EXISTING_WINDOW_TAB : windowMode;

        if (commandTokens.isEmpty()) {
            throw new IllegalArgumentException("Command tokens must not be empty.");
        }
        if (workingDirectory != null && !Files.isDirectory(workingDirectory)) {
            throw new IllegalArgumentException("Working directory does not exist: " + workingDirectory);
        }
        if (terminalPath != null && !Files.isRegularFile(terminalPath)) {
            throw new IllegalArgumentException("Terminal path does not exist: " + terminalPath);
        }
    }

    public static LaunchRequest forCommandTokens(
            List<String> commandTokens,
            Path workingDirectory,
            ClosePolicy closePolicy,
            TerminalWindowMode windowMode,
            Path terminalPath
    ) {
        return new LaunchRequest(commandTokens, workingDirectory, closePolicy, windowMode, terminalPath);
    }

    public Path effectiveWorkingDirectory() {
        return workingDirectory == null ? null : workingDirectory.toAbsolutePath().normalize();
    }

    public Path effectiveTerminalPath() {
        return terminalPath == null ? null : terminalPath.toAbsolutePath().normalize();
    }
}
