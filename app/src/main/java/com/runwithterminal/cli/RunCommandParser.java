package com.runwithterminal.cli;

import com.runwithterminal.config.AppConfig;
import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.TerminalWindowMode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class RunCommandParser {
    private static final String CALLER_WORKING_DIRECTORY_ENV = "RWT_CALLER_WORKING_DIR";
    private static final String COMMAND_SEPARATOR = "--";

    public RunCommandOptions parse(List<String> arguments, AppConfig appConfig) {
        ClosePolicy closePolicy = appConfig.defaultClosePolicy();
        Path workingDirectory = appConfig.defaultWorkingDirectory();
        TerminalWindowMode windowMode = appConfig.defaultWindowMode();
        Path terminalPath = appConfig.terminalPath();
        List<String> commandTokens = List.of();
        boolean separatorSeen = false;

        for (int index = 0; index < arguments.size(); index++) {
            String argument = arguments.get(index);
            if (COMMAND_SEPARATOR.equals(argument)) {
                separatorSeen = true;
                commandTokens = new ArrayList<>(arguments.subList(index + 1, arguments.size()));
                break;
            }

            switch (argument) {
                case "--close-policy" ->
                        closePolicy = ClosePolicy.fromName(nextValue(arguments, ++index, "--close-policy"))
                                .orElseThrow(() -> new IllegalArgumentException("Invalid close policy. Supported values: keep-open, auto-close"));
                case "--working-dir" -> workingDirectory = Path.of(nextValue(arguments, ++index, "--working-dir"));
                case "--window-mode" ->
                        windowMode = TerminalWindowMode.fromName(nextValue(arguments, ++index, "--window-mode"))
                                .orElseThrow(() -> new IllegalArgumentException("Invalid window mode. Supported values: existing-window-tab, new-window"));
                case "--terminal-path" -> terminalPath = Path.of(nextValue(arguments, ++index, "--terminal-path"));
                default -> throw new IllegalArgumentException("""
                        Separate the command from RunWithTerminal options with --.
                        Example: rwt run -- java -jar FastIot-backend.jar
                        """.trim());
            }
        }

        if (!separatorSeen) {
            throw new IllegalArgumentException("""
                    Separate the command from RunWithTerminal options with --.
                    Example: rwt run -- java -jar FastIot-backend.jar
                    """.trim());
        }

        if (commandTokens.isEmpty()) {
            throw new IllegalArgumentException("""
                    Missing command after --.
                    Example: rwt run -- java -jar FastIot-backend.jar
                    """.trim());
        }

        if (workingDirectory == null) {
            workingDirectory = resolveCallerWorkingDirectory();
        }

        return new RunCommandOptions(commandTokens, workingDirectory, closePolicy, windowMode, terminalPath);
    }

    private Path resolveCallerWorkingDirectory() {
        String callerWorkingDirectory = System.getenv(CALLER_WORKING_DIRECTORY_ENV);
        if (callerWorkingDirectory != null && !callerWorkingDirectory.isBlank()) {
            return Path.of(callerWorkingDirectory).toAbsolutePath().normalize();
        }
        return Path.of("").toAbsolutePath().normalize();
    }

    private String nextValue(List<String> arguments, int index, String optionName) {
        if (index >= arguments.size()) {
            throw new IllegalArgumentException("Missing value for " + optionName);
        }
        return arguments.get(index);
    }
}
