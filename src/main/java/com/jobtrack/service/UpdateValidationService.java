
package com.jobtrack.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobtrack.config.AppConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class UpdateValidationService {

    private static final String MANIFEST_NAME = "update-manifest.json";
    private static final String APP_FOLDER = "JobTrack/";

    private static final long MAX_ARCHIVE_SIZE = 1024L * 1024 * 1024;
    private static final long MAX_MANIFEST_SIZE = 2L * 1024 * 1024;
    private static final long MAX_FILE_SIZE = 1024L * 1024 * 1024;
    private static final long MAX_TOTAL_SIZE = 2L * 1024 * 1024 * 1024;

    private static final int MAX_FILE_COUNT = 20_000;

    private static final Pattern VERSION_PATTERN =
            Pattern.compile("(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)");

    private static final Pattern HASH_PATTERN =
            Pattern.compile("[a-fA-F0-9]{64}");

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ValidationResult validateUpdatePackage(Path zipPath)
            throws IOException {

        if (zipPath == null || !Files.isRegularFile(zipPath)) {
            throw new IOException("Update ZIP file does not exist.");
        }

        if (!zipPath.getFileName().toString()
                .toLowerCase().endsWith(".zip")) {
            throw new IOException("Please select a valid ZIP file.");
        }

        long archiveSize = Files.size(zipPath);

        if (archiveSize <= 0 || archiveSize > MAX_ARCHIVE_SIZE) {
            throw new IOException("Update package size is invalid or too large.");
        }

        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {

            Map<String, ZipEntry> zipEntries = readZipEntries(zipFile);

            ZipEntry manifestEntry = zipEntries.get(MANIFEST_NAME);

            if (manifestEntry == null || manifestEntry.isDirectory()) {
                throw new IOException("Update manifest is missing.");
            }

            if (manifestEntry.getSize() > MAX_MANIFEST_SIZE) {
                throw new IOException("Update manifest is too large.");
            }

            JsonNode manifest = readManifest(zipFile, manifestEntry);

            validateManifestInformation(manifest);

            String newVersion = getRequiredText(manifest, "version");

            if (compareVersions(newVersion, AppConfig.APP_VERSION) <= 0) {
                throw new IOException(
                        "This update is not newer than the installed version.\n"
                                + "Installed version: " + AppConfig.APP_VERSION
                                + "\nPackage version: " + newVersion
                );
            }

            JsonNode filesNode = manifest.get("files");

            if (filesNode == null || !filesNode.isArray()
                    || filesNode.isEmpty()) {
                throw new IOException("Update manifest contains no files.");
            }

            if (filesNode.size() > MAX_FILE_COUNT) {
                throw new IOException("Update package contains too many files.");
            }

            Map<String, FileMetadata> manifestFiles =
                    readManifestFiles(filesNode);

            validateRequiredFiles(manifestFiles);

            Set<String> zipFileNames = new HashSet<>();

            for (Map.Entry<String, ZipEntry> entry : zipEntries.entrySet()) {
                String name = entry.getKey();
                ZipEntry zipEntry = entry.getValue();

                if (name.equals(MANIFEST_NAME)) {
                    continue;
                }

                validateArchivePath(name, zipEntry.isDirectory());

                if (!zipEntry.isDirectory()) {
                    zipFileNames.add(name);

                    if (!manifestFiles.containsKey(name)) {
                        throw new IOException(
                                "Unlisted file found in update package: " + name
                        );
                    }
                }
            }

            if (!zipFileNames.equals(manifestFiles.keySet())) {
                throw new IOException(
                        "The ZIP contents do not match the update manifest."
                );
            }

            long totalVerifiedSize = 0;

            for (Map.Entry<String, FileMetadata> entry
                    : manifestFiles.entrySet()) {

                String filePath = entry.getKey();
                FileMetadata metadata = entry.getValue();

                ZipEntry zipEntry = zipEntries.get(filePath);

                if (zipEntry == null || zipEntry.isDirectory()) {
                    throw new IOException(
                            "Missing update file: " + filePath
                    );
                }

                if (zipEntry.getSize() != metadata.size()) {
                    throw new IOException(
                            "File size mismatch: " + filePath
                    );
                }

                if (metadata.size() > MAX_FILE_SIZE) {
                    throw new IOException(
                            "Update file is too large: " + filePath
                    );
                }

                totalVerifiedSize += metadata.size();

                if (totalVerifiedSize > MAX_TOTAL_SIZE) {
                    throw new IOException(
                            "Total update package content is too large."
                    );
                }

                String actualHash = calculateSha256(zipFile, zipEntry);

                if (!actualHash.equalsIgnoreCase(metadata.sha256())) {
                    throw new IOException(
                            "Checksum verification failed: " + filePath
                    );
                }
            }

            return new ValidationResult(
                    newVersion,
                    manifestFiles.size(),
                    totalVerifiedSize
            );
        }
    }

    private Map<String, ZipEntry> readZipEntries(ZipFile zipFile)
            throws IOException {

        Map<String, ZipEntry> entries = new HashMap<>();

        Iterator<? extends ZipEntry> iterator =
                zipFile.entries().asIterator();

        while (iterator.hasNext()) {
            ZipEntry entry = iterator.next();
            String name = entry.getName();

            if (entries.containsKey(name)) {
                throw new IOException(
                        "Duplicate ZIP entry found: " + name
                );
            }

            entries.put(name, entry);
        }

        return entries;
    }

    private JsonNode readManifest(
            ZipFile zipFile,
            ZipEntry manifestEntry
    ) throws IOException {

        try (InputStream input = zipFile.getInputStream(manifestEntry)) {

            byte[] data = input.readNBytes(
                    Math.toIntExact(MAX_MANIFEST_SIZE + 1)
            );

            if (data.length > MAX_MANIFEST_SIZE) {
                throw new IOException("Update manifest is too large.");
            }

            return objectMapper.readTree(data);
        }
    }

    private void validateManifestInformation(JsonNode manifest)
            throws IOException {

        if (manifest == null || !manifest.isObject()) {
            throw new IOException("Invalid update manifest.");
        }

        JsonNode format = manifest.get("packageFormat");

        if (format == null || !format.isIntegralNumber()
                || format.intValue() != 1) {
            throw new IOException("Unsupported update package format.");
        }

        String appName = getRequiredText(manifest, "appName");
        String packageType = getRequiredText(manifest, "packageType");

        if (!"JobTrack".equals(appName)) {
            throw new IOException("This update package is not for JobTrack.");
        }

        if (!"full-app-image".equals(packageType)) {
            throw new IOException("Unsupported update package type.");
        }

        String version = getRequiredText(manifest, "version");

        if (!VERSION_PATTERN.matcher(version).matches()) {
            throw new IOException("Invalid version format in update manifest.");
        }
    }

    private Map<String, FileMetadata> readManifestFiles(JsonNode filesNode)
            throws IOException {

        Map<String, FileMetadata> files = new HashMap<>();

        for (JsonNode fileNode : filesNode) {

            if (!fileNode.isObject()) {
                throw new IOException("Invalid file entry in update manifest.");
            }

            String path = getRequiredText(fileNode, "path");
            String hash = getRequiredText(fileNode, "sha256");

            JsonNode sizeNode = fileNode.get("size");

            if (sizeNode == null || !sizeNode.isIntegralNumber()
                    || !sizeNode.canConvertToLong()
                    || sizeNode.longValue() < 0) {
                throw new IOException(
                        "Invalid file size in update manifest: " + path
                );
            }

            validateArchivePath(path, false);

            if (!HASH_PATTERN.matcher(hash).matches()) {
                throw new IOException(
                        "Invalid SHA-256 checksum: " + path
                );
            }

            FileMetadata metadata = new FileMetadata(
                    path,
                    hash.toLowerCase(),
                    sizeNode.longValue()
            );

            if (files.putIfAbsent(path, metadata) != null) {
                throw new IOException(
                        "Duplicate file path in manifest: " + path
                );
            }
        }

        return files;
    }

    private void validateArchivePath(String path, boolean directory)
            throws IOException {

        if (path == null || path.isBlank()
                || path.startsWith("/")
                || path.contains("\\")
                || path.contains(":")
                || path.contains("\0")) {
            throw new IOException("Unsafe path in update package.");
        }

        String checkedPath = directory && path.endsWith("/")
                ? path.substring(0, path.length() - 1)
                : path;

        if (!checkedPath.startsWith(APP_FOLDER)
                || checkedPath.length() <= APP_FOLDER.length()) {
            throw new IOException(
                    "Unexpected file location in update package: " + path
            );
        }

        String[] segments = checkedPath.split("/", -1);

        for (String segment : segments) {
            if (segment.isBlank()
                    || segment.equals(".")
                    || segment.equals("..")) {
                throw new IOException(
                        "Unsafe path in update package: " + path
                );
            }
        }

        if (!directory && path.endsWith("/")) {
            throw new IOException("Invalid file path: " + path);
        }
    }

    private void validateRequiredFiles(
            Map<String, FileMetadata> files
    ) throws IOException {

        if (!files.containsKey("JobTrack/JobTrack.exe")) {
            throw new IOException("JobTrack.exe is missing from the update.");
        }

        if (!files.containsKey("JobTrack/app/JobTrack.cfg")) {
            throw new IOException("JobTrack.cfg is missing from the update.");
        }

        if (!files.containsKey("JobTrack/app/.jpackage.xml")) {
            throw new IOException(".jpackage.xml is missing from the update.");
        }

        boolean hasJar = files.keySet().stream()
                .anyMatch(path ->
                        path.matches("JobTrack/app/[^/]+\\.jar")
                );

        if (!hasJar) {
            throw new IOException("Application JAR is missing from the update.");
        }

        boolean hasRuntime = files.keySet().stream()
                .anyMatch(path -> path.startsWith("JobTrack/runtime/"));

        if (!hasRuntime) {
            throw new IOException("Java runtime is missing from the update.");
        }
    }

    private String calculateSha256(
            ZipFile zipFile,
            ZipEntry entry
    ) throws IOException {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            try (InputStream input = zipFile.getInputStream(entry)) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                long totalRead = 0;

                while ((bytesRead = input.read(buffer)) != -1) {

                    totalRead += bytesRead;

                    if (totalRead > MAX_FILE_SIZE) {
                        throw new IOException(
                                "Uncompressed file exceeds the allowed size: "
                                        + entry.getName()
                        );
                    }

                    digest.update(buffer, 0, bytesRead);
                }

                if (totalRead != entry.getSize()) {
                    throw new IOException(
                            "Unexpected file size: " + entry.getName()
                    );
                }
            }

            return HexFormat.of().formatHex(digest.digest());

        } catch (NoSuchAlgorithmException exception) {
            throw new IOException(
                    "SHA-256 algorithm is not available.",
                    exception
            );
        }
    }

    private String getRequiredText(JsonNode node, String field)
            throws IOException {

        JsonNode value = node.get(field);

        if (value == null || !value.isTextual()
                || value.asText().isBlank()) {
            throw new IOException(
                    "Missing or invalid manifest field: " + field
            );
        }

        return value.asText();
    }

    private int compareVersions(String first, String second)
            throws IOException {

        try {
            String[] firstParts = first.split("\\.");
            String[] secondParts = second.split("\\.");

            for (int i = 0; i < 3; i++) {

                long firstNumber = Long.parseLong(firstParts[i]);
                long secondNumber = Long.parseLong(secondParts[i]);

                int comparison = Long.compare(firstNumber, secondNumber);

                if (comparison != 0) {
                    return comparison;
                }
            }

            return 0;

        } catch (NumberFormatException exception) {
            throw new IOException("Invalid application version.", exception);
        }
    }

    public record ValidationResult(
            String version,
            int verifiedFileCount,
            long totalVerifiedSize
    ) {
    }

    private record FileMetadata(
            String path,
            String sha256,
            long size
    ) {
    }
}
