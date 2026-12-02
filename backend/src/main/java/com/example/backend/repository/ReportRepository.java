
package com.example.backend.repository;

import com.example.backend.model.Location;
import com.example.backend.model.LoggedReport;
import com.example.backend.model.Severity;
import com.example.backend.model.Symptom;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.GeoPoint;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Repository
public class ReportRepository {

    private static final String COLLECTION = "reports";

    private final Firestore firestore;

    public ReportRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public void save(LoggedReport report) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", report.getUserId());
        data.put("symptoms", report.getSymptoms().stream().map(Enum::name).toList());
        data.put("location", new GeoPoint(
                report.getLocation().getLatitude(),
                report.getLocation().getLongitude()));
        data.put("severity", report.getSeverity().name());
        data.put("loggedAt", toTimestamp(report.getLoggedAt()));
        data.put("expiresAt", toTimestamp(report.getExpiresAt()));

        try {
            firestore.collection(COLLECTION)
                    .document(report.getReportId())
                    .set(data)
                    .get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while saving report", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Could not save report to Firestore", e);
        }
    }

    public List<LoggedReport> findActive(Instant now) {
        try {
            List<LoggedReport> result = new ArrayList<>();
            for (DocumentSnapshot doc : firestore.collection(COLLECTION)
                    .whereGreaterThan("expiresAt", toTimestamp(now))
                    .get()
                    .get()
                    .getDocuments()) {
                result.add(toReport(doc));
            }
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while loading reports", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Could not load reports from Firestore", e);
        }
    }

    @SuppressWarnings("unchecked")
    private LoggedReport toReport(DocumentSnapshot doc) {
        GeoPoint point = doc.getGeoPoint("location");
        List<String> symptomNames = (List<String>) doc.get("symptoms");

        LoggedReport report = new LoggedReport();
        report.setReportId(doc.getId());
        report.setUserId(doc.getString("userId"));
        report.setSymptoms(symptomNames.stream().map(Symptom::valueOf).toList());
        report.setLocation(new Location(point.getLatitude(), point.getLongitude()));
        report.setSeverity(Severity.valueOf(doc.getString("severity")));
        report.setLoggedAt(toInstant(doc.getTimestamp("loggedAt")));
        report.setExpiresAt(toInstant(doc.getTimestamp("expiresAt")));
        return report;
    }

    private Timestamp toTimestamp(Instant instant) {
        return Timestamp.ofTimeSecondsAndNanos(instant.getEpochSecond(), instant.getNano());
    }

    private Instant toInstant(Timestamp timestamp) {
        return Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos());
    }
}
