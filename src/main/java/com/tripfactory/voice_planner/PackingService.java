package com.tripfactory.voice_planner;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripfactory.voice_planner.rules.PackingItem; // Make sure this import exists
import com.tripfactory.voice_planner.rules.PackingRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

@Service
public class PackingService {

    @Value("${tripfactory.openweathermap.key}")
    private String weatherApiKey;

    @Autowired
    private PolicyService policyService;

    @Autowired
    private List<PackingRule> allRules; 

    // UPDATED RETURN TYPE: Now returns PackingItem objects, not Strings
    public Map<String, List<PackingItem>> generateSmartList(Map<String, Object> tripData) {
        Map<String, List<PackingItem>> finalPackingList = new LinkedHashMap<>();
        
        // 1. BUILD CONTEXT
        Map<String, Object> context = new HashMap<>(tripData);
        Double lat = tripData.get("lat") != null ? ((Number) tripData.get("lat")).doubleValue() : null;
        Double lon = tripData.get("lon") != null ? ((Number) tripData.get("lon")).doubleValue() : null;
        String destination = (String) tripData.get("destination");

        System.out.println("\n📦 --- GENERATING PACKING LIST FOR: " + destination + " ---");

        // 2. FETCH WEATHER
        Map<String, Object> weather = getRealWeather(lat, lon);
        context.putAll(weather);

        // 3. FETCH POLICY
        String isoCode = getIsoCode(destination); 
        Map<String, Object> policies = policyService.getCountryPolicies(isoCode);
        context.putAll(policies);

        // 4. INJECT ALERTS (Safety & Health)
        List<PackingItem> alerts = new ArrayList<>();

        // 👇 NEW: Check if API Failed
        if ((boolean) context.getOrDefault("api_unavailable", false)) {
            alerts.add(new PackingItem("⚠️ System Alert", "Real-time Safety/Health data is currently unavailable (Server 502)."));
        }

        // Safety Advisory (Standard)
        String advisory = (String) context.get("advisoryText");
        if (advisory != null && !advisory.isEmpty()) {
            String prefix = ((double)context.getOrDefault("safetyScore", 0.0) > 3.0) ? "WARNING: " : "NOTE: ";
            alerts.add(new PackingItem(prefix + "Safety Advisory", advisory));
        }

        // Health Alerts
        if ((boolean)context.getOrDefault("hasMalaria", false)) 
            alerts.add(new PackingItem("WARNING: High Malaria Risk", "TuGo Health Alert"));
        
        if ((boolean)context.getOrDefault("hasZika", false)) 
            alerts.add(new PackingItem("WARNING: Zika Virus Risk", "TuGo Health Alert (Pregnant travelers caution)"));

        if (!alerts.isEmpty()) {
            finalPackingList.put("⚠️ Health & Safety Alerts", alerts);
        }
        
        // 5. ADD BASE ESSENTIALS (Wrapped in PackingItem)
        List<PackingItem> docs = new ArrayList<>();
        docs.add(new PackingItem("Passport", "Must be valid for 6 months"));
        docs.add(new PackingItem("Flight Tickets", "Digital or Printed"));
        finalPackingList.put("📄 Important Documents", docs);

        List<PackingItem> clothes = new ArrayList<>();
        clothes.add(new PackingItem("Undergarments", "Daily essentials"));
        clothes.add(new PackingItem("Walking Shoes", "For daily exploration"));
        finalPackingList.put("👕 Clothing & Wearables", clothes);

        // 6. RUN RULE ENGINE
        System.out.println("⚙️ Running Rule Engine (" + allRules.size() + " rules loaded):");

        for (PackingRule rule : allRules) {
            if (rule.matches(context)) {
                // Returns List<PackingItem> now
                List<PackingItem> items = rule.getItems(context);
                
                if (!items.isEmpty()) {
                    System.out.println("   ✅ MATCHED: " + rule.getClass().getSimpleName());
                    finalPackingList.computeIfAbsent(rule.getCategory(), k -> new ArrayList<>()).addAll(items);
                }
            } else {
                 System.out.println("   ⚪ SKIPPED: " + rule.getClass().getSimpleName());
            }
        }
        
        // 7. VISA NOTE
        if (context.containsKey("visaInfo")) {
            // We wrap the visa text as an item so the frontend renders it
            List<PackingItem> docList = finalPackingList.computeIfAbsent("📄 Important Documents", k -> new ArrayList<>());
            docList.add(new PackingItem("NOTE: Visa Requirement", (String) context.get("visaInfo")));
        }

        // 8. METADATA (Raw JSON for LocalStorage)
        if (context.containsKey("raw_advisory_json")) {
            String rawJson = (String) context.get("raw_advisory_json");
            // Store raw JSON in the name, "METADATA" as reason (Frontend will strip this)
            finalPackingList.put("__METADATA__", Collections.singletonList(new PackingItem(rawJson, "RAW_JSON")));
        }

        System.out.println("--------------------------------------------------\n");
        return finalPackingList;
    }

    // --- HELPERS ---

    private Map<String, Object> getRealWeather(Double lat, Double lon) {
        Map<String, Object> result = new HashMap<>();
        result.put("temp", 20.0);
        result.put("rain", false);

        if (lat == null || lon == null) return result;

        try {
            String url = "https://api.openweathermap.org/data/2.5/forecast?lat=" + lat + "&lon=" + lon + "&units=metric&cnt=2&appid=" + weatherApiKey;
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> root = mapper.readValue(response.body(), Map.class);
            List<Map<String, Object>> list = (List<Map<String, Object>>) root.get("list");

            if (list != null && !list.isEmpty()) {
                Map<String, Object> main = (Map<String, Object>) list.get(0).get("main");
                List<Map<String, Object>> weather = (List<Map<String, Object>>) list.get(0).get("weather");
                
                double temp = Double.parseDouble(main.get("temp").toString());
                String desc = weather.get(0).get("main").toString().toLowerCase();
                boolean isRaining = desc.contains("rain") || desc.contains("drizzle");

                result.put("temp", temp);
                result.put("rain", isRaining);
                System.out.println("   🌤️ WEATHER FETCHED: " + temp + "°C | Rain: " + isRaining + " (" + desc + ")");
            }
        } catch (Exception e) { 
            System.out.println("   ❌ Weather API Failed: " + e.getMessage()); 
        }
        return result;
    }

    private String getIsoCode(String destination) {
        if (destination == null || destination.isEmpty()) return "IN";
        String cleanName = destination;
        if (destination.contains(",")) {
            String[] parts = destination.split(",");
            cleanName = parts[parts.length - 1].trim(); 
        }
        String lowerName = cleanName.toLowerCase();
        for (String iso : Locale.getISOCountries()) {
            Locale l = new Locale("", iso);
            String countryName = l.getDisplayCountry(Locale.ENGLISH);
            if (countryName.equalsIgnoreCase(cleanName) || lowerName.contains(countryName.toLowerCase())) {
                System.out.println("   🌍 Detected Country: " + countryName + " (" + iso + ")");
                return iso;
            }
        }
        // Fallbacks
        if (lowerName.contains("usa") || lowerName.contains("america")) return "US";
        if (lowerName.contains("uk") || lowerName.contains("england") || lowerName.contains("britain")) return "GB";
        if (lowerName.contains("uae") || lowerName.contains("dubai")) return "AE";
        if (lowerName.contains("russia")) return "RU";
        if (lowerName.contains("south korea")) return "KR";
        if (lowerName.contains("vietnam")) return "VN";
        
        System.out.println("   ⚠️ Could not map '" + destination + "' to ISO. Defaulting to IN.");
        return "IN"; 
    }
}