package com.example.backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.dto.LocationSummary;
import com.example.backend.model.CampusLocation;
import com.example.backend.model.Location;
import com.example.backend.model.LoggedReport;

// Counts how many active reports are at each campus location,
// so the map can size its dots with real numbers.
@Service
public class ReportSummaryService {

    // A report counts toward a location if it's within this distance of it.
    // Reports farther than this from every location aren't counted.
    static final double MAX_DISTANCE_METERS = 250;

    private final CampusLocationService campusLocationService;
    private final ReportService reportService;

    public ReportSummaryService(CampusLocationService campusLocationService,
                                ReportService reportService) {
        this.campusLocationService = campusLocationService;
        this.reportService = reportService;
    }

    public List<LocationSummary> getSummary() {
        return summarize(campusLocationService.getAll(), reportService.getActiveReports());
    }

    // The counting itself. Kept separate (and static) so it can be tested
    // without Firebase.
    static List<LocationSummary> summarize(List<CampusLocation> locations,
                                           List<LoggedReport> reports) {
        int[] counts = new int[locations.size()];

        for (LoggedReport report : reports) {
            int nearest = findNearestLocation(locations, report.getLocation());
            if (nearest >= 0) {
                counts[nearest]++;
            }
        }

        List<LocationSummary> result = new ArrayList<>();
        for (int i = 0; i < locations.size(); i++) {
            CampusLocation loc = locations.get(i);
            result.add(new LocationSummary(
                    loc.id(), loc.name(), loc.latitude(), loc.longitude(), counts[i]));
        }
        return result;
    }

    // Returns the position (index) of the closest location within
    // MAX_DISTANCE_METERS, or -1 if none is close enough.
    private static int findNearestLocation(List<CampusLocation> locations, Location point) {
        if (point == null) {
            return -1;
        }
        int best = -1;
        double bestDistance = MAX_DISTANCE_METERS;
        for (int i = 0; i < locations.size(); i++) {
            CampusLocation loc = locations.get(i);
            double d = distanceMeters(point.getLatitude(), point.getLongitude(),
                    loc.latitude(), loc.longitude());
            if (d <= bestDistance) {
                bestDistance = d;
                best = i;
            }
        }
        return best;
    }

    // Approximate distance in meters between two points. Accurate enough
    // for distances across a campus.
    static double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double metersPerDegree = 111_320;
        double dy = (lat2 - lat1) * metersPerDegree;
        double dx = (lon2 - lon1) * metersPerDegree
                * Math.cos(Math.toRadians((lat1 + lat2) / 2));
        return Math.sqrt(dx * dx + dy * dy);
    }
}
