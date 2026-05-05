package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

@Component
public class MedicalInfrastructureRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        return (boolean) context.getOrDefault("poor_medical_infra", false);
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        return List.of(
            new PackingItem("Comprehensive Trauma Kit", "Advisory: Local medical facilities are limited"),
            new PackingItem("Sterile Syringe Kit", "Advisory: Sterile equipment may be unavailable"),
            new PackingItem("Water Purification Tablets", "Advisory: Safe water may be scarce")
        );
    }

    @Override
    public String getCategory() { return "💊 Health & Safety"; }
}