package com.runwithterminal.cli;

import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.TerminalWindowMode;
import java.nio.file.Path;
import java.util.List;

public record RunCommandOptions(
        List<String> commandTokens,
        Path workingDirectory,
        ClosePolicy closePolicy,
        TerminalWindowMode windowMode,
        Path terminalPath
) {
    public RunCommandOptions {
        commandTokens = commandTokens == null ? List.of() : List.copyOf(commandTokens);
        if (commandTokens.isEmpty()) {
            throw new IllegalArgumentException("Command tokens must not be empty.");
        }
    }
}
