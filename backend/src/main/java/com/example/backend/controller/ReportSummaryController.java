package com.example.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.LocationSummary;
import com.example.backend.service.ReportSummaryService;

// GET /api/reports/summary
// Returns every campus location with its number of active reports.
// The map uses this to decide how big each dot should be.
@RestController
public class ReportSummaryController {

    private final ReportSummaryService reportSummaryService;

    public ReportSummaryController(ReportSummaryService reportSummaryService) {
        this.reportSummaryService = reportSummaryService;
    }

    @GetMapping("/api/reports/summary")
    public List<LocationSummary> getSummary() {
        return reportSummaryService.getSummary();
    }
}
