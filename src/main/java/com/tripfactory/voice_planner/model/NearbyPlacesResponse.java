package com.tripfactory.voice_planner.model;

import java.util.List;

public class NearbyPlacesResponse {
    private List<NearbyPlace> places;

    // Constructor
    public NearbyPlacesResponse(List<NearbyPlace> places) {
        this.places = places;
    }

    // Default constructor
    public NearbyPlacesResponse() {}

    // Getters and Setters
    public List<NearbyPlace> getPlaces() {
        return places;
    }

    public void setPlaces(List<NearbyPlace> places) {
        this.places = places;
    }
}

