package com.runwithterminal.service;

import com.runwithterminal.model.ClosePolicy;
import com.runwithterminal.model.LaunchRequest;
import com.runwithterminal.model.TerminalLaunchPlan;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CommandBuilder {
    public TerminalLaunchPlan build(Path terminalExecutable, LaunchRequest request) {
        String cmdExpression = buildCommandExpression(request.commandTokens());
        List<String> command = new ArrayList<>();
        command.add(terminalExecutable.toString());
        command.add("-w");
        command.add(request.windowMode().windowTarget());
        command.add("new-tab");

        Path workingDirectory = request.effectiveWorkingDirectory();
        if (workingDirectory != null) {
            command.add("--startingDirectory");
            command.add(workingDirectory.toString());
        }

        command.add("cmd.exe");
        command.add("/d");
        // /s strips the outer quotes we add around the full command string and leaves inner quoting intact.
        command.add("/s");
        command.add(request.closePolicy() == ClosePolicy.KEEP_OPEN ? "/k" : "/c");
        command.add(wrapForCmd(cmdExpression));

        return new TerminalLaunchPlan(terminalExecutable, command, cmdExpression);
    }

    private String buildCommandExpression(List<String> commandTokens) {
        return commandTokens.stream()
                .map(this::escapeLiteralToken)
                .reduce((left, right) -> left + " " + right)
                .orElseThrow(() -> new IllegalArgumentException("Command tokens must not be empty."));
    }

    private String escapeLiteralToken(String token) {
        String escapedPercent = token.replace("%", "%%");
        if (!requiresQuoting(escapedPercent)) {
            return escapedPercent;
        }

        StringBuilder builder = new StringBuilder("\"");
        int backslashCount = 0;
        for (int index = 0; index < escapedPercent.length(); index++) {
            char current = escapedPercent.charAt(index);
            if (current == '\\') {
                backslashCount++;
                continue;
            }

            if (current == '"') {
                builder.append("\\".repeat(backslashCount * 2 + 1));
                builder.append('"');
                backslashCount = 0;
                continue;
            }

            if (backslashCount > 0) {
                builder.append("\\".repeat(backslashCount));
                backslashCount = 0;
            }
            builder.append(current);
        }

        if (backslashCount > 0) {
            builder.append("\\".repeat(backslashCount * 2));
        }
        builder.append('"');
        return builder.toString();
    }

    private String wrapForCmd(String commandExpression) {
        return '"' + commandExpression + '"';
    }

    private boolean requiresQuoting(String token) {
        if (token.isEmpty()) {
            return true;
        }

        for (int index = 0; index < token.length(); index++) {
            char current = token.charAt(index);
            if (Character.isWhitespace(current) || current == '"' || current == '&'
                    || current == '|' || current == '<' || current == '>'
                    || current == '(' || current == ')' || current == '['
                    || current == ']' || current == '{' || current == '}'
                    || current == '^' || current == '=' || current == ';'
                    || current == '!' || current == '\'' || current == '+'
                    || current == ',' || current == '`' || current == '~') {
                return true;
            }
        }
        return false;
    }
}
