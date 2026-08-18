package de.lufthansa.usermaintenance.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class ScriptService {

    private final ConfigService configService =
            new ConfigService();

    private final LogService logService =
            new LogService();

    public String executeScript(String scriptName)
            throws Exception {

        if (scriptName == null || scriptName.isBlank()) {
            throw new IllegalArgumentException(
                    "Script name cannot be null or empty");
        }

        if (scriptName.contains("..")
                || scriptName.startsWith("/")
                || scriptName.contains("\\")) {
            logService.log(
                    "SCRIPT_BLOCKED",
                    scriptName + " - Path traversal attempt");
            throw new RuntimeException(
                    "Invalid script name");
        }

        if (!configService
                .getAllowedScripts()
                .contains(scriptName)) {

            logService.log(
                    "SCRIPT_BLOCKED",
                    scriptName);

            throw new RuntimeException(
                    "Script not allowed");
        }

        Path scriptPath =
                configService
                        .getScriptsDirectory()
                        .resolve(scriptName);

        logService.log(
                "SCRIPT_START",
                scriptName);

        ProcessBuilder pb =
                new ProcessBuilder(
                        scriptPath.toString());

        pb.redirectErrorStream(true);

        Process process =
                pb.start();

        StringBuilder output =
                new StringBuilder();

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(
                                     process.getInputStream()))) {

            String line;

            while ((line = reader.readLine()) != null) {

                output.append(line)
                      .append("\n");
            }
        }

        int exitCode;
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroy();
            logService.log(
                    "SCRIPT_TIMEOUT",
                    scriptName);
            throw new RuntimeException(
                    "Script execution timeout (30 seconds)");
        }
        exitCode = process.exitValue();

        logService.log(
                "SCRIPT_END",
                scriptName
                + " ExitCode="
                + exitCode);

        output.append("\n");
        output.append("Exit Code: ");
        output.append(exitCode);

        return output.toString();
    }
}
