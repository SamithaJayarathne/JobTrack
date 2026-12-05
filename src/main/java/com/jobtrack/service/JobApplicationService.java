
package com.jobtrack.service;

import com.jobtrack.model.JobApplication;
import com.jobtrack.repository.JobApplicationRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class JobApplicationService {

    private final JobApplicationRepository repository;

    public JobApplicationService() {
        this.repository = new JobApplicationRepository();
    }


    public void saveApplication(JobApplication application) {

        if (application == null) {
            throw new IllegalArgumentException("Application cannot be empty.");
        }

        if (application.getStatus() == null
                || application.getStatus().isBlank()) {
            application.setStatus("Applied");
        }

        if (application.getAppliedDate() == null) {
            application.setAppliedDate(LocalDate.now());
        }

        validateApplication(application);
        repository.save(application);
    }


    public List<JobApplication> getAllApplications() {
        return repository.findAll();
    }

    public List<JobApplication> getRecentApplications(int limit) {

        if (limit <= 0) {
            return List.of();
        }

        return repository.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        JobApplication::getAppliedDate,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(limit)
                .toList();
    }

    public JobApplication getApplicationById(int id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found."));
    }

    public void updateApplication(JobApplication application) {
        if (application.getId() <= 0) {
            throw new IllegalArgumentException("Invalid application ID.");
        }

        validateApplication(application);

        if (repository.findById(application.getId()).isEmpty()) {
            throw new IllegalArgumentException("Application not found.");
        }

        repository.update(application);
    }

    public void deleteApplication(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid application ID.");
        }

        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Application not found.");
        }

        repository.deleteById(id);
    }

    public List<JobApplication> searchAndFilter(
            String keyword,
            String status,
            String workingCulture,
            String sortBy
    ) {
        List<JobApplication> applications = repository.findAll();

        // Search by job title, company or role
        if (keyword != null && !keyword.isBlank()) {
            String searchText = keyword.trim().toLowerCase(Locale.ROOT);

            applications = applications.stream()
                    .filter(application ->
                            contains(application.getJobTitle(), searchText)
                                    || contains(application.getCompanyName(), searchText)
                                    || contains(application.getRole(), searchText))
                    .toList();
        }

        // Filter by status
        if (status != null && !status.equalsIgnoreCase("All Statuses")) {
            applications = applications.stream()
                    .filter(application ->
                            status.equalsIgnoreCase(application.getStatus()))
                    .toList();
        }

        // Filter by working culture
        if (workingCulture != null
                && !workingCulture.equalsIgnoreCase("All Cultures")) {
            applications = applications.stream()
                    .filter(application ->
                            workingCulture.equalsIgnoreCase(
                                    application.getWorkingCulture()))
                    .toList();
        }

        // Sorting
        Comparator<JobApplication> comparator;

        if ("Recently Updated".equals(sortBy)) {
            comparator = Comparator.comparing(
                    JobApplication::getUpdatedAt,
                    Comparator.nullsLast(Comparator.reverseOrder())
            );
        } else {
            comparator = Comparator.comparing(
                    JobApplication::getAppliedDate,
                    Comparator.nullsLast(Comparator.reverseOrder())
            );
        }

        return applications.stream()
                .sorted(comparator)
                .toList();
    }

    public long countByStatus(String status) {
        return repository.findAll().stream()
                .filter(application ->
                        status.equalsIgnoreCase(application.getStatus()))
                .count();
    }

    private boolean contains(String value, String searchText) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(searchText);
    }

    private void validateApplication(JobApplication application) {
        if (application == null) {
            throw new IllegalArgumentException("Application cannot be empty.");
        }

        if (application.getJobTitle() == null
                || application.getJobTitle().isBlank()) {
            throw new IllegalArgumentException("Job title is required.");
        }

        if (application.getCompanyName() == null
                || application.getCompanyName().isBlank()) {
            throw new IllegalArgumentException("Company name is required.");
        }

        if (application.getWorkingCulture() == null
                || !List.of("Remote", "On-site", "Hybrid")
                .contains(application.getWorkingCulture())) {
            throw new IllegalArgumentException("Select a valid working culture.");
        }

        if (application.getStatus() == null
                || !List.of("Applied", "Called", "Interview", "Passed", "Selected")
                .contains(application.getStatus())) {
            throw new IllegalArgumentException("Select a valid application status.");
        }

        if (application.getAppliedDate() != null
                && application.getAppliedDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Applied date cannot be in the future.");
        }
    }

    public int getTotalApplicationCount() {
        return repository.countAll();
    }

    // Get application counts grouped by status
    public Map<String, Long> getApplicationStatusDistribution() {

        Map<String, Long> distribution = new LinkedHashMap<>();

        distribution.put("Applied", 0L);
        distribution.put("Called", 0L);
        distribution.put("Interview", 0L);
        distribution.put("Passed", 0L);
        distribution.put("Selected", 0L);

        List<JobApplication> applications = repository.findAll();

        for (JobApplication application : applications) {

            String status = application.getStatus();

            if (distribution.containsKey(status)) {
                distribution.merge(status, 1L, Long::sum);
            }
        }

        return distribution;
    }


    // Get application counts for the last six months
    public Map<String, Long> getMonthlyApplicationActivity() {

        Map<String, Long> monthlyCounts = new LinkedHashMap<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

        YearMonth currentMonth = YearMonth.now();

        // Initialize the last six months with zero
        for (int i = 5; i >= 0; i--) {

            YearMonth month = currentMonth.minusMonths(i);

            monthlyCounts.put(
                    month.format(formatter),
                    0L
            );
        }

        List<JobApplication> applications = repository.findAll();

        for (JobApplication application : applications) {

            if (application.getAppliedDate() == null) {
                continue;
            }

            YearMonth applicationMonth =
                    YearMonth.from(application.getAppliedDate());

            String monthLabel = applicationMonth.format(formatter);

            if (monthlyCounts.containsKey(monthLabel)) {

                monthlyCounts.merge(
                        monthLabel,
                        1L,
                        Long::sum
                );
            }
        }

        return monthlyCounts;
    }
}
