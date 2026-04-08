package com.runwithterminal.cli;

import com.runwithterminal.config.ConfigurationService;
import com.runwithterminal.service.TerminalLaunchService;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliCommandRouterTest {
    @Test
    void shouldRenderRunHelp() {
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();
        CliCommandRouter router = router(outputBuffer, errorBuffer);

        int exitCode = router.execute(List.of("run", "--help"));

        assertEquals(0, exitCode);
        String output = outputBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Basic usage:"));
        assertTrue(output.contains("rwt run -- <command> [args...]"));
        assertEquals("", errorBuffer.toString(StandardCharsets.UTF_8));
    }

    @Test
    void shouldRenderConfigHelp() {
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();
        CliCommandRouter router = router(outputBuffer, errorBuffer);

        int exitCode = router.execute(List.of("config", "--help"));

        assertEquals(0, exitCode);
        String output = outputBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Inspect configuration files used by RunWithTerminal."));
        assertTrue(output.contains("rwt config path"));
        assertEquals("", errorBuffer.toString(StandardCharsets.UTF_8));
    }

    @Test
    void shouldPrintConfigHelpForUnknownConfigSubcommand() {
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();
        CliCommandRouter router = router(outputBuffer, errorBuffer);

        int exitCode = router.execute(List.of("config", "unknown"));

        assertEquals(1, exitCode);
        String error = errorBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(error.contains("Unknown config subcommand: unknown"));
        assertTrue(error.contains("Commands:"));
        assertEquals("", outputBuffer.toString(StandardCharsets.UTF_8));
    }

    private CliCommandRouter router(ByteArrayOutputStream outputBuffer, ByteArrayOutputStream errorBuffer) {
        return new CliCommandRouter(
                new ConfigurationService(),
                new RunCommandParser(),
                new TerminalLaunchService(),
                new PrintStream(outputBuffer, true, StandardCharsets.UTF_8),
                new PrintStream(errorBuffer, true, StandardCharsets.UTF_8)
        );
    }
}
