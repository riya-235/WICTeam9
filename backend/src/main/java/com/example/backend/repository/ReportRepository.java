
package com.example.backend.repository;

import com.example.backend.model.LoggedReport;

import java.util.List;
import java.time.Instant;

public interface ReportRepository {

    // Save a new illness report
    LoggedReport save(LoggedReport report);

    // Retrieve all reports that have not expired
    List<LoggedReport> findActiveReports(Instant currentTime);
}
