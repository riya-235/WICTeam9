package com.example.backend.service;

import com.example.backend.model.Location;
import com.example.backend.model.LoggedReport;
import com.example.backend.model.Severity;
import com.example.backend.model.Symptom;
import com.example.backend.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ReportService {

    private static final Duration REPORT_LIFETIME = Duration.ofDays(5);

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public LoggedReport createReport(String userId, List<Symptom> symptoms,
                                     Location location, Severity severity) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId is required");
        }
        if (symptoms == null || symptoms.isEmpty()) {
            throw new IllegalArgumentException("At least one symptom is required");
        }
        if (severity == null) {
            throw new IllegalArgumentException("severity is required");
        }
        if (location == null
                || location.getLatitude() < -90 || location.getLatitude() > 90
                || location.getLongitude() < -180 || location.getLongitude() > 180) {
            throw new IllegalArgumentException("A valid location is required");
        }

        Instant loggedAt = Instant.now();
        Instant expiresAt = loggedAt.plus(REPORT_LIFETIME);

        LoggedReport report = new LoggedReport();
        report.setReportId(UUID.randomUUID().toString());
        report.setUserId(userId);
        report.setSymptoms(symptoms);
        report.setLocation(location);
        report.setSeverity(severity);
        report.setLoggedAt(loggedAt);
        report.setExpiresAt(expiresAt);

        reportRepository.save(report);
        return report;
    }

    public List<LoggedReport> getActiveReports() {
        return reportRepository.findActive(Instant.now());
    }
}