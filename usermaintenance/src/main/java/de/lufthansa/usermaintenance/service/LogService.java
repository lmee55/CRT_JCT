package de.lufthansa.usermaintenance.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.stream.Stream;

public class LogService {

    private final Path logDirectory;

    private final ConfigService configService =
            new ConfigService();

    private final String hostname;

    private static final String APP_NAME =
            "UserMaintenance";

    public LogService() {

        this.logDirectory =
                configService.getLogsDirectory();

        String host;

        try {

            host =
                    InetAddress
                            .getLocalHost()
                            .getHostName();

        } catch (Exception e) {

            host = "unknown-host";
        }

        this.hostname = host;
    }

    public void log(String message) {

        log("INFO", message);
    }

    public void log(
            String messageType,
            String message) {

        try {

            Files.createDirectories(
                    logDirectory);

            deleteOldLogs();

            String fileName =
                    "usermaintenance-"
                    + LocalDate.now()
                    + ".log";

            Path logFile =
                    logDirectory.resolve(
                            fileName);

            try (BufferedWriter writer =
                         Files.newBufferedWriter(
                                 logFile,
                                 StandardOpenOption.CREATE,
                                 StandardOpenOption.APPEND)) {

                writer.write(
                        createRfc5424Entry(
                                messageType,
                                message));

                writer.newLine();
            }

        } catch (IOException e) {

            e.printStackTrace();
        }
    }

    private String createRfc5424Entry(
            String messageType,
            String message) {

        int priority = 14;

        String version = "1";

        String timestamp =
                OffsetDateTime.now()
                              .toString();

        String procId = "-";

        String msgId =
                messageType;

        return "<"
                + priority
                + ">"
                + version
                + " "
                + timestamp
                + " "
                + hostname
                + " "
                + APP_NAME
                + " "
                + procId
                + " "
                + msgId
                + " - "
                + message;
    }

    private void deleteOldLogs()
            throws IOException {

        int retentionDays =
                configService
                        .getLogRetentionDays();

        LocalDate threshold =
                LocalDate.now()
                         .minusDays(
                                 retentionDays);

        try (Stream<Path> files =
                     Files.list(logDirectory)) {

            files.filter(
                    Files::isRegularFile)
                 .forEach(file -> {

                     try {

                         LocalDate modified =
                                 Files.getLastModifiedTime(file)
                                      .toInstant()
                                      .atZone(
                                              java.time.ZoneId.systemDefault())
                                      .toLocalDate();

                         if (modified.isBefore(threshold)) {

                             Files.deleteIfExists(
                                     file);
                         }

                     } catch (IOException e) {

                         e.printStackTrace();
                     }
                 });
        }
    }
}
