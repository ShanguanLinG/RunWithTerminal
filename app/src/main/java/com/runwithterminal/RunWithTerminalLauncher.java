package com.runwithterminal;

import com.runwithterminal.cli.CliCommandRouter;

public final class RunWithTerminalLauncher {
    private RunWithTerminalLauncher() {
    }

    public static void main(String[] args) {
        int exitCode = new CliCommandRouter().execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
