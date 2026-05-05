package com.tripfactory.voice_planner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

@Service
public class PolicyService {

    @Value("${tripfactory.tugo.key}")
    private String tugoApiKey;

    private static final String TUGO_API_URL = "https://api.tugo.com/v1/travelsafe/countries/";

    public Map<String, Object> getCountryPolicies(String isoCode) {
        Map<String, Object> policies = new HashMap<>();
        if (isoCode == null || isoCode.length() != 2) return policies;

        try {
            String url = TUGO_API_URL + isoCode.toUpperCase();
            System.out.println("   🛡️ Fetching Policy from: " + url); // DEBUG LOG

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("X-Auth-API-Key", tugoApiKey)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                policies.put("raw_advisory_json", response.body());
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.body());

                // 1. SAFETY
                boolean hasWarning = root.path("hasAdvisoryWarning").asBoolean(false);
                policies.put("safetyScore", hasWarning ? 4.0 : 1.0);
                policies.put("advisoryText", root.path("advisoryText").asText());

                // 2. HEALTH
                JsonNode diseases = root.path("health").path("diseasesAndVaccinesInfo");
                policies.put("risk_malaria", analyzeRisk(diseases, "Malaria"));
                policies.put("risk_dengue", analyzeRisk(diseases, "Dengue"));
                policies.put("risk_zika", analyzeRisk(diseases, "Zika"));
                policies.put("risk_yellowfever", analyzeRisk(diseases, "Yellow Fever"));

                // 3. MEDICAL INFRA
                boolean poorMedical = analyzeMedicalInfra(root.path("health").path("healthInfo"));
                policies.put("poor_medical_infra", poorMedical);

                // 4. LAW & CULTURE
                analyzeLaws(root.path("lawAndCulture").path("lawAndCultureInfo"), policies);

                // 5. THREATS
                List<String> specialRisks = new ArrayList<>();
                extractThreats(root.path("safety").path("safetyInfo"), specialRisks);
                extractThreats(root.path("climate").path("climateInfo"), specialRisks);
                policies.put("special_risks", specialRisks);

                // 6. ENTRY
                JsonNode entry = root.path("entryExitRequirement");
                if (!entry.isMissingNode()) {
                    String desc = entry.path("description").asText().replaceAll("\\<.*?\\>", "");
                    policies.put("visaInfo", desc.substring(0, Math.min(desc.length(), 300)) + "...");
                }

                System.out.println("   ✅ God-Level Analysis Complete for " + isoCode);
            } else {
                // 👇 THIS WAS MISSING! 👇
                System.out.println("   ❌ TuGo API Failed: HTTP " + response.statusCode());
                // 👇 ADD THIS: Mark API as failed
                policies.put("api_unavailable", true);
                policies.put("advisoryText", "Service temporarily unavailable. Please verify local news manually.");
                policies.put("safetyScore", 0.0); // Neutral score
            }

        } catch (Exception e) {
            System.out.println("   ❌ Policy Service Crashed: " + e.getMessage());
            // 👇 ADD THIS: Mark API as failed
            policies.put("api_unavailable", true);
            policies.put("advisoryText", "Could not connect to safety server.");
        }
        return policies;
    }

    // --- ANALYZERS ---

    private boolean analyzeMedicalInfra(JsonNode healthInfo) {
        if (!healthInfo.isArray()) return false;
        for (JsonNode item : healthInfo) {
            String desc = item.path("description").asText().toLowerCase();
            // Keywords that suggest you need to bring your own medical gear
            if (desc.contains("limited") || desc.contains("poor") || desc.contains("unavailable") || desc.contains("not up to western standards")) {
                return true;
            }
        }
        return false;
    }

    private void analyzeLaws(JsonNode lawInfo, Map<String, Object> policies) {
        if (!lawInfo.isArray()) return;
        boolean strictMeds = false;
        boolean alcoholBan = false;
        boolean conservative = false;
        boolean strictFood = false; // New
        boolean driving = false; // New

        for (JsonNode item : lawInfo) {
            String cat = item.path("category").asText().toLowerCase();
            String desc = item.path("description").asText().toLowerCase();

            // Drugs
            if (cat.contains("drug") || cat.contains("medication")) {
                if (desc.contains("prescription") || desc.contains("illegal") || desc.contains("strict")) strictMeds = true;
            }
            // Alcohol
            if (cat.contains("alcohol") && (desc.contains("prohibited") || desc.contains("illegal"))) alcoholBan = true;
            // Dress
            if (cat.contains("dress") || desc.contains("conservative")) conservative = true;

            // 👇 NEW: BIOSECURITY (Food Imports)
            if (cat.contains("import") || cat.contains("agriculture") || cat.contains("biosecurity")) {
                if (desc.contains("food") || desc.contains("strict") || desc.contains("animal")) strictFood = true;
            }

            // 👇 NEW: DRIVING
            if (cat.contains("driving") || cat.contains("traffic")) {
                if (desc.contains("permit") || desc.contains("licence") || desc.contains("left")) driving = true;
            }
        }
        policies.put("strict_med_laws", strictMeds);
        policies.put("alcohol_ban", alcoholBan);
        policies.put("conservative_culture", conservative);
        policies.put("strict_food_laws", strictFood); // New Key
        policies.put("driving_info", driving);       // New Key
    }

    private String analyzeRisk(JsonNode diseasesNode, String keyword) {
        if (diseasesNode.isMissingNode()) return "NONE";
        Iterator<String> fieldNames = diseasesNode.fieldNames();
        while (fieldNames.hasNext()) {
            String field = fieldNames.next();
            if (field.toLowerCase().contains(keyword.toLowerCase())) {
                JsonNode list = diseasesNode.path(field);
                if (list.isArray() && list.size() > 0) {
                    String desc = list.get(0).path("description").asText().toLowerCase();
                    if (desc.contains("no risk") || desc.contains("not a risk")) return "NONE";
                    if (desc.contains("sporadic") || desc.contains("rare") || desc.contains("low")) return "LOW";
                    if (desc.contains("high") || desc.contains("common") || desc.contains("prevalent") || desc.contains("outbreak")) return "HIGH";
                    return "MODERATE";
                }
            }
        }
        return "NONE";
    }

    private void extractThreats(JsonNode infoNode, List<String> risks) {
        if (infoNode.isArray()) {
            for (JsonNode item : infoNode) {
                String category = item.path("category").asText().toLowerCase();
                String desc = item.path("description").asText().toLowerCase();

                // Existing
                if (category.contains("bear") || desc.contains("bear")) risks.add("Wildlife Alert: Bears");
                if (category.contains("nuclear") || desc.contains("radiation")) risks.add("Hazard: Radiation/Nuclear Zones");
                if (category.contains("pickpocket") || category.contains("theft")) risks.add("Crime: High Pickpocket Risk");
                
                // 👇 NEW: CYCLONE / TYPHOON SPLIT
                if (category.contains("cyclone")) risks.add("Weather: Tropical Cyclone Season");
                else if (category.contains("typhoon")) risks.add("Weather: Typhoon Risk");

                // 👇 NEW: BUSHFIRES (Crucial for Australia)
                if (category.contains("fire") || desc.contains("bush fire") || desc.contains("forest fire")) {
                    risks.add("Hazard: Bushfire Season (Smoke Risk)");
                }

                // 👇 NEW: EXTREME HEAT
                if (category.contains("heat") || desc.contains("heat wave") || desc.contains("extreme heat")) {
                    risks.add("Weather: Extreme Heat / UV Alert");
                }
            }
        }
    }
}