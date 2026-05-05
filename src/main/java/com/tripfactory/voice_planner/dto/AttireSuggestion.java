package com.tripfactory.voice_planner.dto;

public class AttireSuggestion {
    private int day;
    private String title;
    private String outfit;
    private String footwear;
    private String accessory;
    private String colorPalette;
    private String stylingTip;
    private String reasoning; // The "Why"

    // Constructor, Getters, Setters
    public AttireSuggestion(int day, String title, String outfit, String footwear, String accessory, String colorPalette, String stylingTip, String reasoning) {
        this.day = day;
        this.title = title;
        this.outfit = outfit;
        this.footwear = footwear;
        this.accessory = accessory;
        this.colorPalette = colorPalette;
        this.stylingTip = stylingTip;
        this.reasoning = reasoning;
    }

    // Getters are mandatory for JSON serialization
    public int getDay() { return day; }
    public String getTitle() { return title; }
    public String getOutfit() { return outfit; }
    public String getFootwear() { return footwear; }
    public String getAccessory() { return accessory; }
    public String getColorPalette() { return colorPalette; }
    public String getStylingTip() { return stylingTip; }
    public String getReasoning() { return reasoning; }
}