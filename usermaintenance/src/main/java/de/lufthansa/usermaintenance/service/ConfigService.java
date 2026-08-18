package de.lufthansa.usermaintenance.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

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

        ObjectMapper objectMapper =
                new ObjectMapper();

        JsonNode root =
                objectMapper.readTree(json);

        JsonNode optionsArray =
                root.get("options");

        if (optionsArray != null && optionsArray.isArray()) {
            optionsArray.forEach(option -> {
                JsonNode scriptNode =
                        option.get("script");
                if (scriptNode != null) {
                    String script =
                            scriptNode.asText();
                    if (!script.isBlank()) {
                        scripts.add(script);
                    }
                }
            });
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
