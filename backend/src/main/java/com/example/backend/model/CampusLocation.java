package com.example.backend.model;

// One campus location from resources/data/locations.json
// (a housing college, Geisel Library, Price Center, ...).
public record CampusLocation(
        int id,
        String name,
        double latitude,
        double longitude) {
}
