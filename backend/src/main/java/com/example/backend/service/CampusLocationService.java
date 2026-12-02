package com.example.backend.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.example.backend.model.CampusLocation;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

// Loads the list of campus locations from resources/data/locations.json
// once, when the backend starts.
@Service
public class CampusLocationService {

    private static final String LOCATIONS_FILE = "data/locations.json";

    private final List<CampusLocation> locations;

    public CampusLocationService() {
        try (InputStream in = new ClassPathResource(LOCATIONS_FILE).getInputStream()) {
            this.locations = List.copyOf(JsonMapper.builder().build()
                    .readValue(in, new TypeReference<List<CampusLocation>>() { }));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + LOCATIONS_FILE, e);
        }
    }

    public List<CampusLocation> getAll() {
        return locations;
    }
}
