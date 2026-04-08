package com.runwithterminal.service;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TerminalLocatorTest {
    @Test
    void shouldUsePreferredTerminalPathBeforeAutoDetection() throws Exception {
        Path terminalExecutable = Files.createTempFile("run-with-terminal", ".exe");
        try {
            TerminalLocator locator = new TerminalLocator(new ProcessExecutor());

            Path result = locator.locate(terminalExecutable).orElseThrow();

            assertEquals(terminalExecutable.toAbsolutePath().normalize(), result);
        } finally {
            Files.deleteIfExists(terminalExecutable);
        }
    }
}
