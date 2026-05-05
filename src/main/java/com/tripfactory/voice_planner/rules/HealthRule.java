package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class HealthRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        return isRisk(context, "risk_malaria") || isRisk(context, "risk_dengue");
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        List<PackingItem> items = new ArrayList<>();
        
        // Add specific items based on context
        if ("HIGH".equals(context.get("risk_malaria"))) {
            items.add(new PackingItem("Malaria Prophylaxis", "High Malaria Risk area"));
        }
        if (isRisk(context, "risk_dengue")) {
            items.add(new PackingItem("Strong Insect Repellent (DEET)", "Prevents Dengue/Mosquitoes"));
        }
        return items;
    }

    private boolean isRisk(Map<String, Object> context, String key) {
        return !"NONE".equals(context.getOrDefault(key, "NONE"));
    }

    @Override
    public String getCategory() { return "💊 Health & Safety"; }
}