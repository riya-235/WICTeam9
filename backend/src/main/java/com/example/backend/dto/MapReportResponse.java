package com.example.backend.dto;

import java.time.Instant;
import java.util.List;

import com.example.backend.model.LoggedReport;
import com.example.backend.model.Severity;
import com.example.backend.model.Symptom;

public record MapReportResponse(
        String reportId,
        List<Symptom> symptoms,
        double latitude,
        double longitude,
        Severity severity,
        Instant loggedAt,
        Instant expiresAt) {

    public static MapReportResponse from(LoggedReport report) {
        return new MapReportResponse(
                report.getReportId(),
                report.getSymptoms(),
                report.getLocation().getLatitude(),
                report.getLocation().getLongitude(),
                report.getSeverity(),
                report.getLoggedAt(),
                report.getExpiresAt());
    }
}