package com.runwithterminal;

import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.LaunchRequest;
import com.runwithterminal.model.TerminalWindowMode;
import com.runwithterminal.service.CommandBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandBuilderTest {
    private final CommandBuilder commandBuilder = new CommandBuilder();

    @Test
    void shouldBuildRawCommandForKeepOpenMode() {
        LaunchRequest request = LaunchRequest.forCommandTokens(
                java.util.List.of("java", "-jar", "server.jar"),
                null,
                ClosePolicy.KEEP_OPEN,
                TerminalWindowMode.EXISTING_WINDOW_TAB,
                null
        );

        var plan = commandBuilder.build(Path.of("C:\\Users\\bilib\\AppData\\Local\\Microsoft\\WindowsApps\\wt.exe"), request);

        assertEquals("-w", plan.command().get(1));
        assertEquals("0", plan.command().get(2));
        assertEquals("new-tab", plan.command().get(3));
        assertEquals("cmd.exe", plan.command().get(4));
        assertEquals("/d", plan.command().get(5));
        assertEquals("/s", plan.command().get(6));
        assertEquals("/k", plan.command().get(plan.command().size() - 2));
        assertEquals("\"java -jar server.jar\"", plan.command().getLast());
        assertEquals("java -jar server.jar", plan.cmdExpression());
    }

    @Test
    void shouldBuildAutoCloseCommandWithWorkingDirectory() throws Exception {
        Path tempDirectory = Files.createTempDirectory("run-with-terminal");
        try {
            LaunchRequest request = LaunchRequest.forCommandTokens(
                    java.util.List.of("java", "-jar", "server.jar", "--nogui"),
                    tempDirectory,
                    ClosePolicy.AUTO_CLOSE,
                    TerminalWindowMode.NEW_WINDOW,
                    null
            );

            var plan = commandBuilder.build(Path.of("C:\\wt.exe"), request);

            assertEquals("new", plan.command().get(2));
            assertEquals("/d", plan.command().get(plan.command().size() - 4));
            assertEquals("/s", plan.command().get(plan.command().size() - 3));
            assertEquals("/c", plan.command().get(plan.command().size() - 2));
            assertTrue(plan.command().contains("--startingDirectory"));
            assertTrue(plan.command().contains(tempDirectory.toAbsolutePath().normalize().toString()));
            assertEquals("\"java -jar server.jar --nogui\"", plan.command().getLast());
            assertEquals("java -jar server.jar --nogui", plan.cmdExpression());
        } finally {
            Files.deleteIfExists(tempDirectory);
        }
    }

    @Test
    void shouldEscapeLiteralCommandTokensForCmd() {
        LaunchRequest request = LaunchRequest.forCommandTokens(
                java.util.List.of("python", "-c", "print('a b')", "100%"),
                null,
                ClosePolicy.AUTO_CLOSE,
                TerminalWindowMode.EXISTING_WINDOW_TAB,
                null
        );

        var plan = commandBuilder.build(Path.of("C:\\wt.exe"), request);

        assertEquals("python -c \"print('a b')\" 100%%", plan.cmdExpression());
        assertEquals("\"python -c \"print('a b')\" 100%%\"", plan.command().getLast());
        assertEquals("/s", plan.command().get(plan.command().size() - 3));
        assertEquals("/c", plan.command().get(plan.command().size() - 2));
    }

    @Test
    void shouldQuoteCmdMetacharactersInLiteralTokens() {
        LaunchRequest request = LaunchRequest.forCommandTokens(
                java.util.List.of("echo", "foo&bar", "[abc]", "caret^value"),
                null,
                ClosePolicy.AUTO_CLOSE,
                TerminalWindowMode.EXISTING_WINDOW_TAB,
                null
        );

        var plan = commandBuilder.build(Path.of("C:\\wt.exe"), request);

        assertEquals("echo \"foo&bar\" \"[abc]\" \"caret^value\"", plan.cmdExpression());
    }
}
