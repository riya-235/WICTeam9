
package com.example.backend.dto;

import com.example.backend.model.Location;
import com.example.backend.model.Severity;
import com.example.backend.model.Symptom;

import java.time.LocalDate;
import java.util.List;

public class ReportResponse {

    private String reportId;
    private Location location;
    private List<Symptom> symptoms;
    private Severity severity;
    private LocalDate loggedDate;

    public ReportResponse(String reportId,
                          Location location,
                          List<Symptom> symptoms,
                          Severity severity,
                          LocalDate loggedDate) {

        this.reportId = reportId;
        this.location = location;
        this.symptoms = symptoms;
        this.severity = severity;
        this.loggedDate = loggedDate;
    }

    public String getReportId() {
        return reportId;
    }

    public Location getLocation() {
        return location;
    }

    public List<Symptom> getSymptoms() {
        return symptoms;
    }

    public Severity getSeverity() {
        return severity;
    }

    public LocalDate getLoggedDate() {
        return loggedDate;
    }
}
