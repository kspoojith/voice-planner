package com.tripfactory.voice_planner.util;

public enum WeatherType {
    CLEAR,
    CLOUDS,
    RAIN,
    DRIZZLE,
    THUNDERSTORM,
    SNOW,
    MIST,
    FOG,
    HOT,
    COLD,
    UNKNOWN;

    public static WeatherType from(String value) {
        if (value == null || value.isEmpty()) {
            return UNKNOWN;
        }
        try {
            return WeatherType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }

    public boolean isOutdoorFriendly() {
        return this == CLEAR || this == CLOUDS;
    }

    public boolean requiresIndoor() {
        return this == RAIN || this == SNOW || this == THUNDERSTORM;
    }
}
