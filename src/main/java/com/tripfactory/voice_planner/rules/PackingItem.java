package com.tripfactory.voice_planner.rules;

public class PackingItem {
    private String name;
    private String reason;

    public PackingItem(String name, String reason) {
        this.name = name;
        this.reason = reason;
    }

    public String getName() { return name; }
    public String getReason() { return reason; }
    
    // Override toString so it prints nicely in logs
    @Override
    public String toString() { return name + " (" + reason + ")"; }
}