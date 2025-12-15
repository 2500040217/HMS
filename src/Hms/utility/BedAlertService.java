package Hms.utility;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BedAlertService {
    private final Path logFile;
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public BedAlertService(String logFilePath) {
        this.logFile = Paths.get(logFilePath);
    }

    public void updateAlert(String msg) {
        String line = String.format("[%s] ALERT: %s%n", LocalDateTime.now().format(F), msg);
        try {
            Files.createDirectories(logFile.getParent() == null ? Paths.get(".") : logFile.getParent());
            Files.write(logFile, line.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Failed to write alert log: " + e.getMessage());
        }
    }
}
