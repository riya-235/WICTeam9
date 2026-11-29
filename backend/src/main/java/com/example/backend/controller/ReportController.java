
package com.example.backend.controller;

import com.example.backend.dto.ReportRequest;
import com.example.backend.dto.ReportResponse;
import com.example.backend.dto.ReportSummary;
import com.example.backend.service.ReportService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // POST: Submit a new illness report
    @PostMapping
    public ResponseEntity<ReportResponse> submitReport(
            @RequestBody ReportRequest request) {

        ReportResponse response =
                reportService.submitReport(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET: Retrieve all active illness reports
    @GetMapping
    public ResponseEntity<List<ReportResponse>> getReports() {

        return ResponseEntity.ok(
                reportService.getReports()
        );
    }

    // GET: Retrieve aggregated counts for the map
    @GetMapping("/summary")
    public ResponseEntity<List<ReportSummary>> getReportSummary() {

        return ResponseEntity.ok(
                reportService.getReportSummary()
        );
    }

    // Handle invalid report submissions
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidReport(
            IllegalArgumentException exception) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error", exception.getMessage()
                ));
    }
}
