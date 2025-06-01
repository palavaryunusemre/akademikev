package com.eva.akademikev.cronJob;
import com.eva.akademikev.services.abstracts.EmailService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;

@Component
@RequiredArgsConstructor
public class DatabaseBackupScheduler {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseBackupScheduler.class);

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    // Backup directory inside the container
    private static final String BACKUP_DIR = "/backup/";

    // Maximum number of backups to keep
    private static final int MAX_BACKUPS = 7;
    private final EmailService emailService;

    /**
     * Scheduled job to backup PostgreSQL database every day at 3:00 AM
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void backupDatabase() {
        logger.info("Starting database backup process...");

        try {
            // Extract database name from JDBC URL
            String dbName = extractDatabaseName(dbUrl);

            // Create formatted timestamp for backup file name
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFileName = dbName + "_" + timestamp + ".sql";
            String backupFilePath = BACKUP_DIR + backupFileName;

            // Ensure backup directory exists
            createBackupDirectory();

            // Build pg_dump command
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "pg_dump",
                    "-h", "postgres",
                    "-U", dbUsername,
                    "-F", "c",  // Custom format (compressed)
                    "-b",       // Include large objects
                    "-v",       // Verbose mode
                    "-f", backupFilePath,
                    dbName
            );

            // Set PostgreSQL password as environment variable
            processBuilder.environment().put("PGPASSWORD", dbPassword);

            // Start backup process
            Process process = processBuilder.start();

            // Capture output
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            // Capture error output
            StringBuilder errorOutput = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
            }

            // Wait for process to complete
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                logger.info("Database backup completed successfully: {}", backupFilePath);
                emailService.sendBackUpEmail(backupFilePath);
                deleteOldBackups();
            } else {
                logger.error("Database backup failed. Exit code: {}", exitCode);
                logger.error("Error output: {}", errorOutput);
                logger.error("Standard output: {}", output);
            }

        } catch (Exception e) {
            logger.error("Error during database backup", e);
        }
    }

    /**
     * Extract database name from JDBC URL
     */
    private String extractDatabaseName(String jdbcUrl) {
        // Format: jdbc:postgresql://postgres:5432/QuestionWorld
        int lastSlashIndex = jdbcUrl.lastIndexOf("/");
        return jdbcUrl.substring(lastSlashIndex + 1);
    }

    /**
     * Create backup directory if it does not exist
     */
    private void createBackupDirectory() throws Exception {
        File backupDir = new File(BACKUP_DIR);
        if (!backupDir.exists()) {
            if (!backupDir.mkdirs()) {
                throw new Exception("Failed to create backup directory: " + BACKUP_DIR);
            }
        }
    }

    /**
     * Delete old backups, keeping only the most recent MAX_BACKUPS
     */
    private void deleteOldBackups() {
        try {
            File backupDir = new File(BACKUP_DIR);
            File[] backupFiles = backupDir.listFiles((dir, name) -> name.endsWith(".sql"));

            if (backupFiles != null && backupFiles.length > MAX_BACKUPS) {
                logger.info("Found {} backup files, keeping {} most recent ones", backupFiles.length, MAX_BACKUPS);

                // Sort files by last modified date (oldest first)
                Arrays.sort(backupFiles, Comparator.comparingLong(File::lastModified));

                // Delete oldest files
                int filesToDelete = backupFiles.length - MAX_BACKUPS;
                for (int i = 0; i < filesToDelete; i++) {
                    if (backupFiles[i].delete()) {
                        logger.info("Deleted old backup file: {}", backupFiles[i].getName());
                    } else {
                        logger.warn("Failed to delete old backup file: {}", backupFiles[i].getName());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error while cleaning up old backups", e);
        }
    }
}
