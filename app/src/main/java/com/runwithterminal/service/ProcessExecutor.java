package com.runwithterminal.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ProcessExecutor {
    public ProcessResult execute(List<String> command) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();
        String output;
        try (var inputStream = process.getInputStream()) {
            output = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
        int exitCode = process.waitFor();
        return new ProcessResult(exitCode, output);
    }
}
