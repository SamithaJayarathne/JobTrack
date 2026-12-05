
package com.jobtrack.service;

import com.jobtrack.model.JobApplication;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class CsvExportService {

    public void exportApplications(
            List<JobApplication> applications,
            Path destination
    ) throws IOException {

        if (applications == null) {
            throw new IllegalArgumentException(
                    "Applications list cannot be null."
            );
        }

        if (destination == null) {
            throw new IllegalArgumentException(
                    "Export destination cannot be null."
            );
        }

        Path parent = destination.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                destination,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        )) {

            // UTF-8 BOM helps Microsoft Excel recognize UTF-8.
            writer.write('\uFEFF');

            writer.write(
                    "ID,Job Title,Company,Description,Role,Location," +
                            "Working Culture,Status,Job URL,Salary Range," +
                            "Applied Date,Notes,Created At,Updated At"
            );
            writer.newLine();

            for (JobApplication application : applications) {

                String[] values = {
                        String.valueOf(application.getId()),
                        application.getJobTitle(),
                        application.getCompanyName(),
                        application.getDescription(),
                        application.getRole(),
                        application.getLocation(),
                        application.getWorkingCulture(),
                        application.getStatus(),
                        application.getJobUrl(),
                        application.getSalaryRange(),
                        application.getAppliedDate() == null
                                ? "" : application.getAppliedDate().toString(),
                        application.getNotes(),
                        application.getCreatedAt() == null
                                ? "" : application.getCreatedAt().toString(),
                        application.getUpdatedAt() == null
                                ? "" : application.getUpdatedAt().toString()
                };

                for (int i = 0; i < values.length; i++) {
                    if (i > 0) {
                        writer.write(',');
                    }

                    writer.write(escapeCsv(values[i]));
                }

                writer.newLine();
            }
        }
    }

    private String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        String escaped = value.replace("\"", "\"\"");

        // Quote values containing commas, quotes or line breaks.
        if (escaped.contains(",")
                || escaped.contains("\"")
                || escaped.contains("\n")
                || escaped.contains("\r")) {

            return "\"" + escaped + "\"";
        }

        return escaped;
    }
}
