package com.runwithterminal.model;

import java.nio.file.Path;
import java.util.List;

public record TerminalLaunchPlan(Path terminalExecutable, List<String> command, String cmdExpression) {
    public TerminalLaunchPlan {
        command = List.copyOf(command);
    }
}
