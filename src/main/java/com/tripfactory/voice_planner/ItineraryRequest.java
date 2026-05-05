package com.tripfactory.voice_planner; // Note the underscore

public class ItineraryRequest {
    private String text;

    public ItineraryRequest() {}

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}