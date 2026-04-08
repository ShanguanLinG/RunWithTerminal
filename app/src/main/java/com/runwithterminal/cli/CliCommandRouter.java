package com.runwithterminal.cli;

import com.runwithterminal.config.AppConfig;
import com.runwithterminal.config.ConfigurationService;
import com.runwithterminal.model.LaunchRequest;
import com.runwithterminal.service.TerminalLaunchService;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

public final class CliCommandRouter {
    private static final String RUN_HELP_TEXT = """
            RunWithTerminal

            Start a command in Windows Terminal.

            Basic usage:
              rwt run -- <command> [args...]

            Full usage:
              rwt run [--close-policy keep-open|auto-close] [--working-dir <path>] [--window-mode existing-window-tab|new-window] [--terminal-path <path>] -- <command> [args...]

            Options for "rwt run":
              --close-policy keep-open   Keep the tab open after the command finishes
              --close-policy auto-close  Close the tab after the command finishes
              --working-dir <path>       Start the command in the given directory
              --window-mode <mode>       Choose existing-window-tab or new-window
              --terminal-path <path>     Use the given wt.exe path instead of auto-detection
            Use -- to separate RunWithTerminal options from the command to execute.

            Examples:
              rwt run -- java -jar server.jar
              rwt run -- python script.py
              rwt run -- npm run dev
              rwt run --close-policy auto-close --working-dir C:\\apps --window-mode new-window -- java -jar server.jar --nogui
              rwt run --terminal-path C:\\Tools\\WindowsTerminal\\wt.exe -- java -jar server.jar
              rwt run --help
            """;

    private static final String CONFIG_HELP_TEXT = """
            RunWithTerminal

            Inspect configuration files used by RunWithTerminal.

            Usage:
              rwt config show
              rwt config path
              rwt config --help

            Commands:
              show   Print the active configuration content
              path   Print the config file path
            """;

    private static final String HELP_TEXT = """
            %s

            Other commands:
              rwt reload
              rwt config show
              rwt config path
              rwt config --help
              rwt run --help
              rwt help
            """.formatted(RUN_HELP_TEXT.stripTrailing());

    private final ConfigurationService configurationService;
    private final RunCommandParser runCommandParser;
    private final TerminalLaunchService terminalLaunchService;
    private final PrintStream output;
    private final PrintStream error;

    public CliCommandRouter() {
        this(
                new ConfigurationService(),
                new RunCommandParser(),
                new TerminalLaunchService(),
                System.out,
                System.err
        );
    }

    CliCommandRouter(
            ConfigurationService configurationService,
            RunCommandParser runCommandParser,
            TerminalLaunchService terminalLaunchService,
            PrintStream output,
            PrintStream error
    ) {
        this.configurationService = configurationService;
        this.runCommandParser = runCommandParser;
        this.terminalLaunchService = terminalLaunchService;
        this.output = output;
        this.error = error;
    }

    public int execute(String[] args) {
        return execute(Arrays.asList(args));
    }

    int execute(List<String> args) {
        if (args.isEmpty()) {
            output.print(HELP_TEXT);
            return 0;
        }

        return switch (args.getFirst()) {
            case "run" -> executeRun(args.subList(1, args.size()));
            case "reload" -> executeReload();
            case "config" -> executeConfig(args.subList(1, args.size()));
            case "help", "--help", "-h" -> {
                output.print(HELP_TEXT);
                yield 0;
            }
            default -> {
                error.println("Unknown subcommand: " + args.getFirst());
                error.println();
                error.print(HELP_TEXT);
                yield 1;
            }
        };
    }

    private int executeRun(List<String> args) {
        if (isHelpRequest(args)) {
            output.print(RUN_HELP_TEXT);
            return 0;
        }

        try {
            AppConfig config = configurationService.loadActiveConfig();
            RunCommandOptions options = runCommandParser.parse(args, config);
            LaunchRequest request = LaunchRequest.forCommandTokens(
                    options.commandTokens(),
                    options.workingDirectory(),
                    options.closePolicy(),
                    options.windowMode(),
                    options.terminalPath()
            );
            terminalLaunchService.launch(request);
            output.println("Command sent to Windows Terminal.");
            return 0;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            error.println(exception.getMessage());
            return 1;
        }
    }

    private int executeReload() {
        try {
            AppConfig config = configurationService.reload();
            output.println("Configuration reloaded.");
            output.print(configurationService.render(config));
            return 0;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            error.println(exception.getMessage());
            return 1;
        }
    }

    private int executeConfig(List<String> args) {
        if (isHelpRequest(args)) {
            output.print(CONFIG_HELP_TEXT);
            return 0;
        }

        if (args.isEmpty()) {
            error.println("Missing config action. Supported actions: show, path");
            error.println();
            error.print(CONFIG_HELP_TEXT);
            return 1;
        }

        return switch (args.getFirst()) {
            case "show" -> {
                try {
                    output.print(configurationService.render(configurationService.loadActiveConfig()));
                    yield 0;
                } catch (IllegalArgumentException | IllegalStateException exception) {
                    error.println(exception.getMessage());
                    yield 1;
                }
            }
            case "path" -> {
                output.println("config: " + configurationService.paths().configPath());
                yield 0;
            }
            default -> {
                error.println("Unknown config subcommand: " + args.getFirst());
                error.println();
                error.print(CONFIG_HELP_TEXT);
                yield 1;
            }
        };
    }

    private boolean isHelpRequest(List<String> args) {
        return args.size() == 1 && ("--help".equals(args.getFirst()) || "-h".equals(args.getFirst()));
    }
}
