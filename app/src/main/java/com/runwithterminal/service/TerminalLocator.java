package com.runwithterminal.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class TerminalLocator {
    private final ProcessExecutor processExecutor;

    public TerminalLocator() {
        this(new ProcessExecutor());
    }

    TerminalLocator(ProcessExecutor processExecutor) {
        this.processExecutor = processExecutor;
    }

    public Optional<Path> locate(Path preferredTerminalPath) {
        if (preferredTerminalPath != null) {
            return Optional.of(preferredTerminalPath.toAbsolutePath().normalize());
        }

        Optional<Path> windowsApps = locateWindowsAppsStub();
        if (windowsApps.isPresent()) {
            return windowsApps;
        }

        Optional<Path> fromPath = locateFromPath();
        if (fromPath.isPresent()) {
            return fromPath;
        }

        return locateFromAppxPackage();
    }

    public Optional<Path> locate() {
        return locate(null);
    }

    private Optional<Path> locateWindowsAppsStub() {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData == null || localAppData.isBlank()) {
            return Optional.empty();
        }

        Path candidate = Path.of(localAppData, "Microsoft", "WindowsApps", "wt.exe");
        return Files.exists(candidate) ? Optional.of(candidate) : Optional.empty();
    }

    private Optional<Path> locateFromPath() {
        try {
            ProcessResult result = processExecutor.execute(List.of("where", "wt.exe"));
            if (result.exitCode() != 0 || result.output().isBlank()) {
                return Optional.empty();
            }
            for (String line : result.output().lines().toList()) {
                Path candidate = Path.of(line.trim());
                if (Files.exists(candidate)) {
                    return Optional.of(candidate);
                }
            }
            return Optional.empty();
        } catch (IOException exception) {
            return Optional.empty();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    private Optional<Path> locateFromAppxPackage() {
        String script = "$pkg = Get-AppxPackage Microsoft.WindowsTerminal -ErrorAction SilentlyContinue; "
                + "if ($pkg) { Join-Path $pkg.InstallLocation 'wt.exe' }";
        try {
            ProcessResult result = processExecutor.execute(List.of(
                    "powershell",
                    "-NoProfile",
                    "-Command",
                    script
            ));
            if (result.exitCode() != 0 || result.output().isBlank()) {
                return Optional.empty();
            }

            Path candidate = Path.of(result.output().strip());
            return Files.exists(candidate) ? Optional.of(candidate) : Optional.empty();
        } catch (IOException exception) {
            return Optional.empty();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }
}
