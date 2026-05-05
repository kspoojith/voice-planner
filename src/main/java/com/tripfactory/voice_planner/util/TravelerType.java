package com.tripfactory.voice_planner.util;

public enum TravelerType {
    FAMILY,
    SOLO,
    COUPLE,
    FRIENDS,
    SENIOR,
    UNKNOWN;

    public static TravelerType from(String value) {
        if (value == null || value.isEmpty()) {
            return SOLO;  // Default to SOLO
        }
        try {
            return TravelerType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return SOLO;
        }
    }
}
