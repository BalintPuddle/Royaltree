package balintpuddle.io.file;

import balintpuddle.utils.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AppDirectories {
    private static final Path APP_DIRECTORY = Paths.get(System.getProperty("user.home"), "AppData", "Local", "Royaltree");

    public static void init() {
        try {
            Files.createDirectories(APP_DIRECTORY);
            Files.createDirectories(getLogsDirectory());
            Files.createDirectories(getBackupsDirectory());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Path getAppDirectory() {
        return APP_DIRECTORY;
    }

    public static Path getLogsDirectory() {
        return APP_DIRECTORY.resolve("logs");
    }

    public static Path getBackupsDirectory() {
        return APP_DIRECTORY.resolve("backups");
    }
}
