package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

@Component
public class SafetyRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        double score = (double) context.getOrDefault("safetyScore", 0.0);
        return score > 3.5; // Only trigger if dangerous
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        return List.of(
            new PackingItem("Travel Safety Money Belt", "Advisory: High caution recommended"),
            new PackingItem("Portable Door Lock", "Extra security for hotel accommodation"),
            new PackingItem("Emergency Whistle", "Personal safety precaution")
        );
    }

    @Override
    public String getCategory() { return "✨ Essentials"; }
}