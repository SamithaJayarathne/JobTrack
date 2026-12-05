
package com.jobtrack.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Enumeration;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class UpdateInstallationService {

    private static final String APP_NAME = "JobTrack";

    private static final Path EXPECTED_INSTALL_PATH =
            Path.of(
                    System.getenv("LOCALAPPDATA"),
                    "Programs",
                    APP_NAME
            ).toAbsolutePath().normalize();


    public Path detectInstallationPath() throws IOException {

        String command = ProcessHandle.current()
                .info()
                .command()
                .orElseThrow(() ->
                        new IOException("Unable to detect the running application path.")
                );

        Path executablePath = Path.of(command)
                .toAbsolutePath()
                .normalize();

        String executableName = executablePath
                .getFileName()
                .toString();

        Path installationPath;

        if (executableName.equalsIgnoreCase("JobTrack.exe")) {

            // jpackage native launcher
            installationPath = executablePath.getParent();

        } else if (
                executableName.equalsIgnoreCase("java.exe")
                        || executableName.equalsIgnoreCase("javaw.exe")
        ) {

            // Java runtime executable:
            // JobTrack/runtime/bin/java.exe
            Path binDirectory = executablePath.getParent();

            if (binDirectory == null
                    || binDirectory.getParent() == null
                    || binDirectory.getParent().getParent() == null) {

                throw new IOException("Invalid Java runtime path.");
            }

            installationPath = binDirectory
                    .getParent()
                    .getParent();

        } else {

            throw new IOException(
                    "Unsupported application executable: " + executableName
            );
        }

        installationPath = installationPath
                .toAbsolutePath()
                .normalize();

        Path expectedPath = Path.of(
                System.getenv("LOCALAPPDATA"),
                "Programs",
                "JobTrack"
        ).toAbsolutePath().normalize();

        if (!Files.exists(installationPath.resolve("JobTrack.exe"))) {
            throw new IOException("JobTrack launcher not found.");
        }

        if (!Files.exists(installationPath.resolve("app").resolve("JobTrack.cfg"))) {
            throw new IOException("Invalid JobTrack installation directory.");
        }

        if (!installationPath.equals(expectedPath)) {
            throw new IOException(
                    "JobTrack must be launched from its installed directory:\n"
                            + expectedPath
            );
        }

        return installationPath;
    }


    public Path prepareUpdatePackage(Path zipPath)
            throws IOException {

        Path installationPath = detectInstallationPath();

        Path localAppData = Path.of(
                System.getenv("LOCALAPPDATA")
        );

        Path workDirectory = Files.createDirectories(
                localAppData.resolve("JobTrack/update-work")
        );

        Path updateDirectory = Files.createTempDirectory(
                workDirectory,
                "update-"
        );

        Path stagingDirectory = updateDirectory.resolve("staged-app");

        Files.createDirectories(stagingDirectory);

        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {

            Enumeration<? extends ZipEntry> entries =
                    zipFile.entries();

            while (entries.hasMoreElements()) {

                ZipEntry entry = entries.nextElement();

                String entryName = entry.getName();

                if (!entryName.startsWith("JobTrack/")) {
                    continue;
                }

                String relativePath =
                        entryName.substring("JobTrack/".length());

                if (relativePath.isBlank()) {
                    continue;
                }

                Path destination = stagingDirectory
                        .resolve(relativePath)
                        .normalize();

                if (!destination.startsWith(stagingDirectory)) {
                    throw new IOException(
                            "Unsafe update package path detected."
                    );
                }

                if (entry.isDirectory()) {

                    Files.createDirectories(destination);

                } else {

                    Files.createDirectories(
                            destination.getParent()
                    );

                    try (InputStream inputStream =
                                 zipFile.getInputStream(entry)) {

                        Files.copy(
                                inputStream,
                                destination,
                                StandardCopyOption.REPLACE_EXISTING
                        );
                    }
                }
            }

        } catch (IOException exception) {

            deleteDirectory(updateDirectory);
            throw exception;
        }

        if (!Files.isRegularFile(
                stagingDirectory.resolve("JobTrack.exe"))) {

            deleteDirectory(updateDirectory);

            throw new IOException(
                    "The update package does not contain JobTrack.exe."
            );
        }

        return updateDirectory;
    }

    public Process launchUpdater(Path updateDirectory)
            throws IOException {

        Path installationPath = detectInstallationPath();

        Path stagingPath = updateDirectory.resolve("staged-app")
                .toAbsolutePath()
                .normalize();

        if (!Files.isRegularFile(
                stagingPath.resolve("JobTrack.exe"))) {

            throw new IOException(
                    "Prepared update files could not be found."
            );
        }

        Path localAppData = Path.of(
                System.getenv("LOCALAPPDATA")
        );

        Path workDirectory = Files.createDirectories(
                localAppData.resolve("JobTrack/update-work")
        );

        Path backupRoot = Files.createDirectories(
                localAppData.resolve("JobTrack/update-backups")
        );

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
        );

        Path backupPath = backupRoot.resolve(
                "JobTrack-" + timestamp
        );

        Path updaterScript = workDirectory.resolve(
                "apply-update.ps1"
        );

        try (InputStream resource = getClass()
                .getResourceAsStream("/updater/apply-update.ps1")) {

            if (resource == null) {
                throw new IOException(
                        "Updater script was not found in application resources."
                );
            }

            Files.copy(
                    resource,
                    updaterScript,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        long currentProcessId = ProcessHandle.current().pid();

        ProcessBuilder processBuilder = new ProcessBuilder(
                "powershell.exe",
                "-NoProfile",
                "-ExecutionPolicy",
                "Bypass",
                "-WindowStyle",
                "Hidden",
                "-File",
                updaterScript.toString(),
                "-InstallPath",
                installationPath.toString(),
                "-StagingPath",
                stagingPath.toString(),
                "-BackupPath",
                backupPath.toString(),
                "-ProcessId",
                String.valueOf(currentProcessId),
                "-LauncherPath",
                installationPath.resolve("JobTrack.exe").toString()
        );

        processBuilder.directory(workDirectory.toFile());

        return processBuilder.start();
    }

    private void deleteDirectory(Path directory)
            throws IOException {

        if (!Files.exists(directory)) {
            return;
        }

        try (var paths = Files.walk(directory)) {

            for (Path path : paths
                    .sorted(Comparator.reverseOrder())
                    .toList()) {

                Files.deleteIfExists(path);
            }
        }
    }
}
