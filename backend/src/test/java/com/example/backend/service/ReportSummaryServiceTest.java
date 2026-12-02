package com.example.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.backend.dto.LocationSummary;
import com.example.backend.model.CampusLocation;
import com.example.backend.model.Location;
import com.example.backend.model.LoggedReport;

// These tests don't need Firebase: they use made-up reports.
class ReportSummaryServiceTest {

    private static final CampusLocation GEISEL =
            new CampusLocation(9, "Geisel Library", 32.8811, -117.2376);
    private static final CampusLocation PRICE_CENTER =
            new CampusLocation(10, "Price Center", 32.8797, -117.2362);

    private static LoggedReport reportAt(double latitude, double longitude) {
        LoggedReport report = new LoggedReport();
        report.setLocation(new Location(latitude, longitude));
        return report;
    }

    @Test
    void countsReportsAtEachLocation() {
        List<LoggedReport> reports = List.of(
                reportAt(32.8811, -117.2376),   // exactly at Geisel
                reportAt(32.8811, -117.2376),   // exactly at Geisel
                reportAt(32.8797, -117.2362));  // exactly at Price Center

        List<LocationSummary> summary =
                ReportSummaryService.summarize(List.of(GEISEL, PRICE_CENTER), reports);

        assertThat(summary).extracting(LocationSummary::name, LocationSummary::reportCount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Geisel Library", 2),
                        org.assertj.core.groups.Tuple.tuple("Price Center", 1));
    }

    @Test
    void reportCountsTowardTheNearestLocation() {
        // A little closer to Price Center than to Geisel
        List<LoggedReport> reports = List.of(reportAt(32.8800, -117.2365));

        List<LocationSummary> summary =
                ReportSummaryService.summarize(List.of(GEISEL, PRICE_CENTER), reports);

        assertThat(summary.get(0).reportCount()).isZero();  // Geisel
        assertThat(summary.get(1).reportCount()).isEqualTo(1); // Price Center
    }

    @Test
    void reportFarFromCampusIsNotCounted() {
        // Downtown San Diego, far from every campus location
        List<LoggedReport> reports = List.of(reportAt(32.7157, -117.1611));

        List<LocationSummary> summary =
                ReportSummaryService.summarize(List.of(GEISEL, PRICE_CENTER), reports);

        assertThat(summary).allMatch(s -> s.reportCount() == 0);
    }

    @Test
    void locationsWithNoReportsStillAppearWithZero() {
        List<LocationSummary> summary =
                ReportSummaryService.summarize(List.of(GEISEL, PRICE_CENTER), List.of());

        assertThat(summary).hasSize(2).allMatch(s -> s.reportCount() == 0);
    }

    @Test
    void loadsAllTenLocationsFromLocationsJson() {
        List<CampusLocation> locations = new CampusLocationService().getAll();

        assertThat(locations).hasSize(10);
        assertThat(locations).extracting(CampusLocation::name)
                .contains("John Muir College", "Geisel Library", "Eighth College");
    }

    @Test
    void campusLocationsAreFarEnoughApartToTellApart() {
        // If two locations were closer than MAX_DISTANCE_METERS, reports between
        // them could be counted at the wrong one. This checks they're spread out.
        List<CampusLocation> locations = new CampusLocationService().getAll();
        double closest = Double.MAX_VALUE;
        for (int i = 0; i < locations.size(); i++) {
            for (int j = i + 1; j < locations.size(); j++) {
                CampusLocation a = locations.get(i);
                CampusLocation b = locations.get(j);
                closest = Math.min(closest, ReportSummaryService.distanceMeters(
                        a.latitude(), a.longitude(), b.latitude(), b.longitude()));
            }
        }
        System.out.printf("Closest two campus locations are %.0f m apart%n", closest);
        assertThat(closest).isGreaterThan(100);
    }
}
