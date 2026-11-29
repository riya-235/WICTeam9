
package com.example.backend.dto;

public class ReportSummary {

    private double latitude;
    private double longitude;
    private long count;

    public ReportSummary(double latitude,
                         double longitude,
                         long count) {

        this.latitude = latitude;
        this.longitude = longitude;
        this.count = count;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public long getCount() {
        return count;
    }
}
