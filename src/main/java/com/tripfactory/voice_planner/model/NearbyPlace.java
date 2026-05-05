package com.tripfactory.voice_planner.model;

public class NearbyPlace {
    private String name;
    private String type;
    private double rating;

    // Constructor
    public NearbyPlace(String name, String type, double rating) {
        this.name = name;
        this.type = type;
        this.rating = rating;
    }

    // Default constructor
    public NearbyPlace() {}

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}

