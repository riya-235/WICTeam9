
package com.example.backend.service;

import com.example.backend.dto.ReportRequest;
import com.example.backend.dto.ReportResponse;
import com.example.backend.dto.ReportSummary;
import com.example.backend.model.Location;
import com.example.backend.model.LoggedReport;
import com.example.backend.repository.ReportRepository;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

@Service
public class ReportService {

    private static final Duration REPORT_LIFETIME =
            Duration.ofDays(5);

    private final ReportRepository repository;

    public ReportService(ReportRepository repository) {
        this.repository = repository;
    }
    // Retrieve active reports for internal campus location aggregation
    public List<LoggedReport> getActiveReports() {
        return repository.findActive(Instant.now());
}

    // Submit a new anonymous illness report
    public ReportResponse submitReport(ReportRequest request) {

        validateReport(request);

        Instant now = Instant.now();

        LoggedReport report = new LoggedReport();

        report.setReportId(UUID.randomUUID().toString());
        report.setUserId(null);
        report.setSymptoms(request.getSymptoms());
        report.setLocation(groupLocation(request.getLocation()));
        report.setSeverity(request.getSeverity());
        report.setLoggedAt(now);
        report.setExpiresAt(now.plus(REPORT_LIFETIME));

        repository.save(report);

        return toResponse(report);
    }

    // Retrieve all active illness reports
    public List<ReportResponse> getReports() {

        List<LoggedReport> reports =
                repository.findActive(Instant.now());

        List<ReportResponse> responses = new ArrayList<>();

        for (LoggedReport report : reports) {
            responses.add(toResponse(report));
        }

        return responses;
    }

    // Aggregate reports by geographical area
    public List<ReportSummary> getReportSummary() {

        List<LoggedReport> reports =
                repository.findActive(Instant.now());

        Map<String, Long> counts = new HashMap<>();

        Map<String, Location> locations = new HashMap<>();

        for (LoggedReport report : reports) {

            Location location =
                    groupLocation(report.getLocation());

            String key = location.getLatitude()
                    + "," + location.getLongitude();

            counts.merge(key, 1L, Long::sum);

            locations.put(key, location);
        }

        List<ReportSummary> summaries = new ArrayList<>();

        for (String key : counts.keySet()) {

            Location location = locations.get(key);

            summaries.add(new ReportSummary(
                    location.getLatitude(),
                    location.getLongitude(),
                    counts.get(key)
            ));
        }

        return summaries;
    }

    // Group nearby coordinates into geographical areas
    private Location groupLocation(Location location) {

        double latitude =
                Math.round(location.getLatitude() * 1000.0)
                        / 1000.0;

        double longitude =
                Math.round(location.getLongitude() * 1000.0)
                        / 1000.0;

        return new Location(latitude, longitude);
    }

    // Convert internal report into anonymous public response
    private ReportResponse toResponse(LoggedReport report) {

        return new ReportResponse(
                report.getReportId(),
                groupLocation(report.getLocation()),
                report.getSymptoms(),
                report.getSeverity(),
                report.getLoggedAt()
                        .atZone(ZoneId.of("America/Los_Angeles"))
                        .toLocalDate()
        );
    }

    // Validate incoming report information
    private void validateReport(ReportRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Report is required"
            );
        }

        if (request.getLocation() == null) {
            throw new IllegalArgumentException(
                    "Location is required"
            );
        }

        if (request.getSymptoms() == null ||
                request.getSymptoms().isEmpty() ||
                request.getSymptoms().contains(null)) {

            throw new IllegalArgumentException(
                    "At least one valid symptom is required"
            );
        }

        if (request.getSeverity() == null) {
            throw new IllegalArgumentException(
                    "Severity is required"
            );
        }

        double latitude =
                request.getLocation().getLatitude();

        double longitude =
                request.getLocation().getLongitude();

        if (!Double.isFinite(latitude) ||
                !Double.isFinite(longitude) ||
                latitude < -90 || latitude > 90 ||
                longitude < -180 || longitude > 180) {

            throw new IllegalArgumentException(
                    "Invalid location coordinates"
            );
        }
    }
}
