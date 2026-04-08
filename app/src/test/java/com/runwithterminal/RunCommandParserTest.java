package com.runwithterminal;

import com.runwithterminal.cli.RunCommandParser;
import com.runwithterminal.config.AppConfig;
import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.TerminalWindowMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RunCommandParserTest {
    private final RunCommandParser parser = new RunCommandParser();

    @Test
    void shouldParseRunOptionsBeforeCommand() throws Exception {
        Path tempDirectory = Files.createTempDirectory("run-with-terminal");
        Path terminalExecutable = Files.createTempFile("run-with-terminal", ".exe");
        try {
            var options = parser.parse(List.of(
                    "--close-policy", "auto-close",
                    "--working-dir", tempDirectory.toString(),
                    "--terminal-path", terminalExecutable.toString(),
                    "--",
                    "java", "-jar", "app.jar", "--spring.profiles.active=prod"
            ), AppConfig.defaults());

            assertEquals(ClosePolicy.AUTO_CLOSE, options.closePolicy());
            assertEquals(tempDirectory, options.workingDirectory());
            assertEquals(List.of("java", "-jar", "app.jar", "--spring.profiles.active=prod"), options.commandTokens());
            assertEquals(TerminalWindowMode.EXISTING_WINDOW_TAB, options.windowMode());
            assertEquals(terminalExecutable, options.terminalPath());
        } finally {
            Files.deleteIfExists(tempDirectory);
            Files.deleteIfExists(terminalExecutable);
        }
    }

    @Test
    void shouldParseCommandTokensAfterSeparator() {
        var options = parser.parse(List.of("--", "npm", "run", "dev"), AppConfig.defaults());

        assertEquals(List.of("npm", "run", "dev"), options.commandTokens());
        assertEquals(ClosePolicy.KEEP_OPEN, options.closePolicy());
    }

    @Test
    void shouldParseWindowModeOverride() {
        var options = parser.parse(List.of("--window-mode", "new-window", "--", "npm", "run", "dev"), AppConfig.defaults());

        assertEquals(TerminalWindowMode.NEW_WINDOW, options.windowMode());
        assertEquals(List.of("npm", "run", "dev"), options.commandTokens());
    }

    @Test
    void shouldFailWhenCommandDoesNotUseSeparator() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(List.of("java", "-jar", "app.jar"), AppConfig.defaults())
        );

        assertEquals("""
                Separate the command from RunWithTerminal options with --.
                Example: rwt run -- java -jar FastIot-backend.jar
                """.trim(), exception.getMessage());
    }

    @Test
    void shouldFailWhenRunCommandIsMissing() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(List.of("--"), AppConfig.defaults())
        );

        assertEquals("""
                Missing command after --.
                Example: rwt run -- java -jar FastIot-backend.jar
                """.trim(), exception.getMessage());
    }

    @Test
    void shouldFailWhenRunCommandHasNoSeparator() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(List.of(), AppConfig.defaults())
        );

        assertEquals("""
                Separate the command from RunWithTerminal options with --.
                Example: rwt run -- java -jar FastIot-backend.jar
                """.trim(), exception.getMessage());
    }
}
