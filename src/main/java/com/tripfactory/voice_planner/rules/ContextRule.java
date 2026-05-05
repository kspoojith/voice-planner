package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ContextRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        List<String> risks = (List<String>) context.get("special_risks");
        return risks != null && !risks.isEmpty();
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        List<PackingItem> items = new ArrayList<>();
        List<String> risks = (List<String>) context.get("special_risks");
        
        if (risks != null) {
            for (String risk : risks) {
                // Existing
                if (risk.contains("Bear")) items.add(new PackingItem("Bear Bell / Spray", risk));
                if (risk.contains("Radiation")) items.add(new PackingItem("Radiation Monitor", risk));
                
                // 👇 NEW: CYCLONES
                if (risk.contains("Cyclone") || risk.contains("Typhoon")) 
                    items.add(new PackingItem("Emergency Power Bank & Flashlight", risk));

                // 👇 NEW: BUSHFIRES (Australia Specific)
                if (risk.contains("Bushfire") || risk.contains("Smoke")) {
                    items.add(new PackingItem("N95 Masks", "Advisory: Bushfire smoke protection"));
                    items.add(new PackingItem("Eye Drops", "Advisory: Smoke irritation relief"));
                }

                // 👇 NEW: EXTREME HEAT (Australia Specific)
                if (risk.contains("Heat") || risk.contains("UV")) {
                    items.add(new PackingItem("SPF 50+ Sunscreen", "Advisory: Extreme UV / Heatwave"));
                    items.add(new PackingItem("Electrolyte Packets", "Advisory: Risk of Dehydration"));
                    items.add(new PackingItem("Wide-brimmed Hat", "Advisory: Sun protection"));
                }
            }
        }
        return items;
    }

    @Override
    public String getCategory() { return "⚠️ Special Context Alerts"; }
}