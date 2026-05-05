package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class WeatherRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        // Match if Rain=True OR if "Monsoon" was found in special risks
        boolean rainForecast = (boolean) context.getOrDefault("rain", false);
        List<String> risks = (List<String>) context.getOrDefault("special_risks", new ArrayList<>());
        boolean monsoonRisk = risks.toString().contains("Monsoon");
        
        return rainForecast || monsoonRisk;
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        return List.of(
            new PackingItem("Raincoat or Poncho", "Weather: Rain/Monsoon forecast detected"),
            new PackingItem("Waterproof Shoe Covers", "To keep shoes dry in wet conditions"),
            new PackingItem("Compact Umbrella", "Useful for light showers")
        );
    }

    @Override
    public String getCategory() { return "👕 Clothing & Wearables"; }
}