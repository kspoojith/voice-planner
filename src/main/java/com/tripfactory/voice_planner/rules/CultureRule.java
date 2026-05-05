package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

@Component
public class CultureRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        return (boolean) context.getOrDefault("conservative_culture", false);
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        return List.of(
            new PackingItem("Modest Clothing (Cover shoulders/knees)", "Conservative local culture/laws"),
            new PackingItem("Scarf/Shawl", "Required for entering religious sites")
        );
    }

    @Override
    public String getCategory() { return "👕 Clothing & Wearables"; }
}