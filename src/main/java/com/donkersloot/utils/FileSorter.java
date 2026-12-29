package com.donkersloot.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.stream.Stream;

public class FileSorter {

    public static void main(String[] args) {
        String version = resolveVersion();

        // Standalone --version / -v flag: print the version and exit successfully.
        if (args.length == 1 && ("--version".equals(args[0]) || "-v".equals(args[0]))) {
            System.out.println("FileSorter " + version);
            return;
        }

        if (args.length != 2) {
            System.err.println("Usage: java com.donkersloot.utils.FileSorter <input_directory> <output_directory>");
            System.exit(1);
        }

        System.out.println("FileSorter " + version);

        Path inputDir = Paths.get(args[0]);
        Path outputDir = Paths.get(args[1]);

        if (!Files.exists(inputDir) || !Files.isDirectory(inputDir)) {
            System.err.println("Error: Input directory does not exist or is not a directory.");
            System.exit(1);
        }

        try {
            processDirectory(inputDir, outputDir);
            System.out.println("File sorting complete.");
        } catch (IOException e) {
            System.err.println("Error processing directories: " + e.getMessage());
        }
    }

    /**
     * Resolves the project version for display. The version lives in exactly one
     * place: {@code <version>} in pom.xml, which the JAR manifest carries as
     * Implementation-Version (via maven-jar-plugin's addDefaultImplementationEntries).
     * When running from plain classes (no manifest), falls back to "dev".
     */
    private static String resolveVersion() {
        Package pkg = FileSorter.class.getPackage();
        String implementationVersion = (pkg != null) ? pkg.getImplementationVersion() : null;
        return (implementationVersion != null) ? "v" + implementationVersion : "dev";
    }

    private static void processDirectory(Path inputDir, Path outputDir) throws IOException {
        try (Stream<Path> paths = Files.walk(inputDir)) {
            paths.filter(Files::isRegularFile).forEach(file -> {
                try {
                    moveFile(file, outputDir);
                } catch (IOException e) {
                    System.err.println("Failed to move file " + file.toString() + ": " + e.getMessage());
                }
            });
        }
    }

    private static void moveFile(Path file, Path outputDir) throws IOException {
        // Get last modified time
        BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
        Instant lastModifiedTime = attrs.lastModifiedTime().toInstant();
        ZonedDateTime zdt = lastModifiedTime.atZone(ZoneId.systemDefault());

        // Format YYYY/MM
        String year = String.format("%04d", zdt.getYear());
        String month = String.format("%02d", zdt.getMonthValue());

        // Create target directory structure
        Path targetDir = outputDir.resolve(year).resolve(month);
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }

        Path targetFile = targetDir.resolve(file.getFileName());

        // Check if file already exists in the output directory
        if (Files.exists(targetFile)) {
            System.out.println("Skipped (already exists): " + targetFile.toString());
            return;
        }

        // Move the file
        Files.move(file, targetFile);
        System.out.println("Moved: " + file.toString() + " -> " + targetFile.toString());
    }
}
