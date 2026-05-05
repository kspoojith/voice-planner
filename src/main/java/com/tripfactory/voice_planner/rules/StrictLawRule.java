package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class StrictLawRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        // Run if ANY of these flags are true
        return (boolean) context.getOrDefault("strict_med_laws", false) ||
               (boolean) context.getOrDefault("strict_food_laws", false) ||
               (boolean) context.getOrDefault("driving_info", false);
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        List<PackingItem> items = new ArrayList<>();

        // Drugs
        if ((boolean) context.getOrDefault("strict_med_laws", false)) {
            items.add(new PackingItem("Doctor's Prescription (English)", "Strict Drug Laws apply"));
            items.add(new PackingItem("Original Med Packaging", "Required by customs"));
        }

        // 👇 NEW: FOOD BIOSECURITY (Crucial for Australia/NZ)
        if ((boolean) context.getOrDefault("strict_food_laws", false)) {
            items.add(new PackingItem("WARNING: NO Fresh Food/Fruit", "Strict Biosecurity Fines apply"));
            items.add(new PackingItem("Declare Hiking Boots", "Customs may inspect soil on shoes"));
        }

        // 👇 NEW: DRIVING
        if ((boolean) context.getOrDefault("driving_info", false)) {
            items.add(new PackingItem("International Driving Permit", "Required to drive/rent car"));
        }

        return items;
    }

    @Override
    public String getCategory() { return "📄 Important Documents"; }
}