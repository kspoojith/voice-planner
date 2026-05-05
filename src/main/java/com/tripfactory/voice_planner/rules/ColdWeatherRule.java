package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

@Component
public class ColdWeatherRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        double temp = (double) context.getOrDefault("temp", 25.0);
        return temp < 15.0;
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        double temp = (double) context.getOrDefault("temp", 0.0);
        String reason = "Forecast: " + temp + "°C"; // Dynamic Reason!
        
        return List.of(
            new PackingItem("Heavy Woolen Jacket/Coat", reason),
            new PackingItem("Thermals (Top & Bottom)", "Essential for freezing temps"),
            new PackingItem("Warm Beanie & Gloves", reason)
        );
    }

    @Override
    public String getCategory() { return "👕 Clothing & Wearables"; }
}