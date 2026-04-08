package com.runwithterminal.config;

import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.TerminalWindowMode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationServiceTest {
    @Test
    void shouldCreateDefaultYamlOnFirstLoad() throws Exception {
        Path tempDirectory = Files.createTempDirectory("run-with-terminal-config");
        try {
            ConfigurationService service = serviceFor(tempDirectory);

            AppConfig config = service.loadActiveConfig();

            assertEquals(ClosePolicy.KEEP_OPEN, config.defaultClosePolicy());
            assertEquals(TerminalWindowMode.EXISTING_WINDOW_TAB, config.defaultWindowMode());
            assertTrue(Files.exists(tempDirectory.resolve("config.yml")));
        } finally {
            deleteRecursively(tempDirectory);
        }
    }

    @Test
    void shouldReloadYaml() throws Exception {
        Path tempDirectory = Files.createTempDirectory("run-with-terminal-config");
        Path workingDirectory = Files.createTempDirectory("run-with-terminal-working-dir");
        Path terminalExecutable = Files.createTempFile("run-with-terminal", ".exe");
        try {
            Files.writeString(tempDirectory.resolve("config.yml"), """
                    defaults:
                      closePolicy: auto-close
                      workingDirectory: %s
                      windowMode: new-window
                      terminalPath: %s
                    """.formatted(workingDirectory, terminalExecutable), StandardCharsets.UTF_8);

            ConfigurationService service = serviceFor(tempDirectory);
            AppConfig config = service.reload();

            assertEquals(ClosePolicy.AUTO_CLOSE, config.defaultClosePolicy());
            assertEquals(workingDirectory.toAbsolutePath().normalize(), config.defaultWorkingDirectory());
            assertEquals(TerminalWindowMode.NEW_WINDOW, config.defaultWindowMode());
            assertEquals(terminalExecutable.toAbsolutePath().normalize(), config.terminalPath());
        } finally {
            deleteRecursively(tempDirectory);
            deleteRecursively(workingDirectory);
            Files.deleteIfExists(terminalExecutable);
        }
    }

    @Test
    void shouldLoadYamlDirectlyWithoutCache() throws Exception {
        Path tempDirectory = Files.createTempDirectory("run-with-terminal-config");
        try {
            Files.writeString(tempDirectory.resolve("config.yml"), """
                    defaults:
                      closePolicy: auto-close
                      workingDirectory: null
                      windowMode: existing-window-tab
                      terminalPath: null
                    """, StandardCharsets.UTF_8);

            ConfigurationService service = serviceFor(tempDirectory);
            AppConfig config = service.loadActiveConfig();

            assertEquals(ClosePolicy.AUTO_CLOSE, config.defaultClosePolicy());
            assertEquals(TerminalWindowMode.EXISTING_WINDOW_TAB, config.defaultWindowMode());
            assertEquals(null, config.terminalPath());
            assertEquals(1L, Files.list(tempDirectory).count());
        } finally {
            deleteRecursively(tempDirectory);
        }
    }

    @Test
    void shouldFailReloadForInvalidClosePolicy() throws Exception {
        Path tempDirectory = Files.createTempDirectory("run-with-terminal-config");
        try {
            Files.writeString(tempDirectory.resolve("config.yml"), """
                    defaults:
                      closePolicy: later
                      workingDirectory: null
                      windowMode: existing-window-tab
                      terminalPath: null
                    """, StandardCharsets.UTF_8);

            ConfigurationService service = serviceFor(tempDirectory);

            assertThrows(IllegalArgumentException.class, service::reload);
        } finally {
            deleteRecursively(tempDirectory);
        }
    }

    private ConfigurationService serviceFor(Path tempDirectory) {
        return new ConfigurationService(
                new ConfigPaths(
                        tempDirectory,
                        tempDirectory.resolve("config.yml")
                ),
                new YamlConfigLoader(new ConfigValidator())
        );
    }

    private void deleteRecursively(Path path) throws IOException {
        if (path == null || Files.notExists(path)) {
            return;
        }

        Files.walk(path)
                .sorted(Comparator.reverseOrder())
                .forEach(current -> current.toFile().delete());
    }
}
