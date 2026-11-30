package com.example.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.CreateReportRequest;
import com.example.backend.dto.MapReportResponse;
import com.example.backend.model.LoggedReport;
import com.example.backend.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<MapReportResponse> createReport(
            @RequestBody CreateReportRequest request,
            Authentication authentication) {

        String userId = (String) authentication.getPrincipal();

        LoggedReport report = reportService.createReport(
                userId,
                request.symptoms(),
                request.location(),
                request.severity());

        return ResponseEntity.status(HttpStatus.CREATED).body(MapReportResponse.from(report));
    }

    @GetMapping
    public List<MapReportResponse> getActiveReports() {
        return reportService.getActiveReports().stream()
                .map(MapReportResponse::from)
                .toList();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}