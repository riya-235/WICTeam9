package com.example.backend.dto;

import java.util.List;

import com.example.backend.model.Location;
import com.example.backend.model.Severity;
import com.example.backend.model.Symptom;

public record CreateReportRequest(
        List<Symptom> symptoms,
        Location location,
        Severity severity) {
}