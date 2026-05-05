package com.tripfactory.voice_planner.rules;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

@Component
public class VisaRule implements PackingRule {

    @Override
    public boolean matches(Map<String, Object> context) {
        return context.containsKey("visaInfo");
    }

    @Override
    public List<PackingItem> getItems(Map<String, Object> context) {
        return List.of(
            new PackingItem("Printed Visa/Entry Documents", "Mandatory Entry Requirement"),
            new PackingItem("Copy of Return Ticket", "Immigration often requests proof of exit")
        );
    }

    @Override
    public String getCategory() { return "📄 Important Documents"; }
}