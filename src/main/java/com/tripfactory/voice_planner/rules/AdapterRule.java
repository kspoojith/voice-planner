package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AdapterRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        String origin = (String) context.getOrDefault("origin", "India");
        String dest = (String) context.getOrDefault("destination", "");
        // Simple logic: If origin country is NOT in destination name, recommend adapter
        return origin.equalsIgnoreCase("India") && !dest.toLowerCase().contains("india");
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        String dest = (String) context.getOrDefault("destination", "Destination");
        return List.of(
            new PackingItem("Universal Travel Adapter", "Required for power sockets in " + dest),
            new PackingItem("Power Strip / Extension Cord", "To charge multiple devices with one adapter")
        );
    }

    @Override
    public String getCategory() { return "🔌 Electronics"; }
}