package com.example.backend.dto;

// What the map receives for each campus location: where it is and
// how many active (not expired) reports are there.
public record LocationSummary(
        int id,
        String name,
        double latitude,
        double longitude,
        int reportCount) {
}
