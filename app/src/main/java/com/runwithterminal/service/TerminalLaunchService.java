package com.runwithterminal.service;

import com.runwithterminal.model.LaunchRequest;
import com.runwithterminal.model.TerminalLaunchPlan;
import java.io.IOException;
import java.nio.file.Path;

public final class TerminalLaunchService {
    private final TerminalLocator terminalLocator;
    private final CommandBuilder commandBuilder;

    public TerminalLaunchService() {
        this(new TerminalLocator(), new CommandBuilder());
    }

    public TerminalLaunchService(TerminalLocator terminalLocator, CommandBuilder commandBuilder) {
        this.terminalLocator = terminalLocator;
        this.commandBuilder = commandBuilder;
    }

    public TerminalLaunchPlan launch(LaunchRequest request) {
        Path terminalExecutable = terminalLocator.locate(request.effectiveTerminalPath())
                .orElseThrow(() -> new IllegalStateException(
                        "Windows Terminal was not found. Configure terminalPath or use --terminal-path if wt.exe is installed in a custom location."
                ));
        TerminalLaunchPlan plan = commandBuilder.build(terminalExecutable, request);

        try {
            new ProcessBuilder(plan.command()).start();
            return plan;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to launch Windows Terminal.", exception);
        }
    }
}
