package de.lufthansa.usermaintenance.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;

public class ScriptService {

    private final ConfigService configService =
            new ConfigService();

    private final LogService logService =
            new LogService();

    public String executeScript(String scriptName)
            throws Exception {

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

        int exitCode =
                process.waitFor();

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
