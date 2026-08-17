package de.lufthansa.usermaintenance.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConfigService {

    private Path getHomeDirectory() {

        String homeDirectory =
                System.getProperty(
                        "usermaintenance.home",
                        "/opt/usermaintenance");

        return Path.of(homeDirectory);
    }

    public String getConfig() throws Exception {

        Path configFile =
                getHomeDirectory()
                        .resolve("config")
                        .resolve("config.json");

        return Files.readString(configFile);
    }

    public Set<String> getAllowedScripts()
            throws Exception {

        String json = getConfig();

        Set<String> scripts =
                new HashSet<>();

        Pattern pattern =
                Pattern.compile(
                        "\"script\"\\s*:\\s*\"([^\"]*)\"");

        Matcher matcher =
                pattern.matcher(json);

        while (matcher.find()) {

            String script =
                    matcher.group(1);

            if (!script.isBlank()) {

                scripts.add(script);
            }
        }

        return scripts;
    }

    public Path getScriptsDirectory() {

        return getHomeDirectory()
                .resolve("scripts");
    }

    public Path getLogsDirectory() {

        return getHomeDirectory()
                .resolve("logs");
    }

    public int getLogRetentionDays() {

        String retention =
                System.getProperty(
                        "usermaintenance.log.retention.days",
                        "10");

        return Integer.parseInt(retention);
    }
}
