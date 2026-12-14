
package com.example.backend.dto;

import com.example.backend.model.Location;
import com.example.backend.model.Severity;
import com.example.backend.model.Symptom;

import java.util.List;

public class ReportRequest {

    private Location location;
    private List<Symptom> symptoms;
    private Severity severity;

    public ReportRequest() {
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public List<Symptom> getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(List<Symptom> symptoms) {
        this.symptoms = symptoms;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }
}

