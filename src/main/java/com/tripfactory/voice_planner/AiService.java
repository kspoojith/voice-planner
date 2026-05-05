package com.tripfactory.voice_planner;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.*;

@Service
public class AiService {

    @Value("${tripfactory.ai.key}")
    private String apiKey;

    // Set this to TRUE if you want to force mock data without calling the API
    private static final boolean FORCE_MOCK_MODE = false;
    
    public Map<String, Object> extractIntent(String userText) {
        // 1. Check for Forced Mock Mode
        if (FORCE_MOCK_MODE) {
            System.out.println("⚠️ FORCED MOCK MODE ACTIVE");
            return getSmartMockResponse(userText);
        }

        try {
            String geminiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
            String currentDate = LocalDate.now().toString();
            
            // Your Standard Prompt
            String prompt = "You are a travel AI. Plan a trip based on: '" + userText + "'. " +
        "Current Date: " + currentDate + ". " +
        "Rules: " +
        "1. Calculate start date accurately. " +
        "2. Extract 'origin' (default to 'India' if not specified). " +
        "3. Extract 'destination' and its approximate 'latitude' and 'longitude'. " +
        "4. Determine 'travelerType' (Solo, Couple, Family, Friends, Business). " +
        "5. Determine 'tripContext' (Leisure, Adventure, Religious, Business). " +
        "6. Suggest 2 REAL hotels. " +
        "7. Create a dailyPlan. " +
        "8. You can suggest daily plan according to mood of traveler which can be determined by companions. " +
        // 👇 NEW RULE FOR DETAILED TRAVELER BREAKDOWN
        "9. Analyze companion details strictly. Extract counts of Men, Women, Boys, and Girls. " +
        "   - If 'Couple': Default to 1 Male Adult, 1 Female Adult. " +
        "   - If 'Family': Infer husband/wife/kids from text (e.g., 'with 2 kids' -> 1 Male Adult, 1 Female Adult, 1 Boy, 1 Girl if unspecified). " +
        "   - If 'Friends': Infer gender from text (e.g., 'girls trip' -> 0 Males, 4 Females). Default mixed if unspecified. " +
        "Return ONLY raw JSON. " +
        "JSON Structure: " +
        "{" +
        "  'destination': String," +
        "  'origin': String," +
        "  'lat': Number," +
        "  'lon': Number," +
        "  'travelerType': String," +
        "  'tripContext': String," +
        "  'startDate': String," +
        "  'budget': String," +
        "  'currency': String," +
        "  'suggestedHotels': []," +
        // 👇 NEW FIELD: TRAVELER PROFILE (Crucial for Attire)
        "  'travelerProfile': {" +
        "     'description': String, " + // e.g. "Husband, Wife and 2 Kids"
        "     'adultsMale': Int, " +
        "     'adultsFemale': Int, " +
        "     'childrenMale': Int, " +
        "     'childrenFemale': Int" +
        "  }," +
        "  'dailyPlan': [{ 'day': Int, 'title': String, 'activities': [], 'locationNames': [] }]" +
        "}";

            String safeUserText = userText.replace("\"", "'").replace("\n", " ");
            String requestBody = "{ \"contents\": [{ \"parts\": [{ \"text\": \"" + prompt + "\" }] }] }";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(geminiUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 2. CHECK FOR QUOTA ERROR (429) OR OTHER FAILURES
            if (response.statusCode() != 200) {
                System.out.println("❌ API ERROR (" + response.statusCode() + "): " + response.body());
                System.out.println("⚠️ QUOTA EXCEEDED? SWITCHING TO SMART MOCK DATA.");
                return getSmartMockResponse(userText);
            }
            
            return parseGeminiResponse(response.body(), userText);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("⚠️ NETWORK ERROR - SWITCHING TO SMART MOCK DATA");
            return getSmartMockResponse(userText);
        }
    }

    private Map<String, Object> parseGeminiResponse(String responseBody, String originalText) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> root = mapper.readValue(responseBody, Map.class);
            
            if (root.containsKey("error")) {
                return getSmartMockResponse(originalText);
            }

            List<Map<String, Object>> candidates = (List<Map<String, Object>>) root.get("candidates");
            if (candidates == null || candidates.isEmpty()) return getSmartMockResponse(originalText);

            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            String cleanJsonText = (String) parts.get(0).get("text");
            
            if (cleanJsonText.contains("```json")) {
                cleanJsonText = cleanJsonText.replace("```json", "").replace("```", "");
            } else if (cleanJsonText.contains("```")) {
                cleanJsonText = cleanJsonText.replace("```", "");
            }
            
            return mapper.readValue(cleanJsonText.trim(), Map.class);

        } catch (Exception e) {
            System.out.println("JSON Parsing Failed. Using Mock.");
            return getSmartMockResponse(originalText);
        }
    }

    // --- SMART MOCK GENERATOR (Uses your provided data) ---
    private Map<String, Object> getSmartMockResponse(String userText) {
        String lowerText = userText.toLowerCase();

        // SCENARIO 1: PRAGUE
        if (lowerText.contains("prague") || lowerText.contains("europe") || lowerText.contains("czech")) {
            return getPragueMock();
        } 
        
        // SCENARIO 2: DEFAULT (SYDNEY) - Matches your specific request
        return getSydneyMock();
    }

    private Map<String, Object> getPragueMock() {
        Map<String, Object> mock = new HashMap<>();
        mock.put("destination", "Prague, Czech Republic");
        mock.put("origin", "India");
        mock.put("lat", 50.0755);
        mock.put("lon", 14.4378);
        mock.put("travelerType", "Couple");
        mock.put("tripContext", "Leisure");
        mock.put("startDate", "2026-01-30");
        mock.put("budget", "10,00,000");
        mock.put("currency", "INR");

        List<String> hotels = new ArrayList<>();
        hotels.add("Grandior Hotel Prague");
        hotels.add("Hotel U Medvidku");
        mock.put("suggestedHotels", hotels);

        List<Map<String, Object>> dailyPlan = new ArrayList<>();
        
        Map<String, Object> day1 = new HashMap<>();
        day1.put("day", 1);
        day1.put("title", "Arrival & Old Town Charm");
        day1.put("activities", Arrays.asList("Arrive at Prague Václav Havel Airport (PRG). Transfer to your hotel and check-in.", "Begin your exploration at the UNESCO-listed Old Town Square.", "Stroll across the iconic Charles Bridge.", "Dinner in the charming Lesser Town (Malá Strana)."));
        dailyPlan.add(day1);

        Map<String, Object> day2 = new HashMap<>();
        day2.put("day", 2);
        day2.put("title", "Castle & River Views");
        day2.put("activities", Arrays.asList("Explore the vast Prague Castle complex.", "Enjoy traditional Czech cuisine.", "Walk through Malá Strana, perhaps take a relaxing Vltava River cruise.", "Indulge in a romantic dinner."));
        dailyPlan.add(day2);

        Map<String, Object> day3 = new HashMap<>();
        day3.put("day", 3);
        day3.put("title", "Jewish Quarter & Departure");
        day3.put("activities", Arrays.asList("Discover the historic Jewish Quarter (Josefov).", "Last-minute souvenir shopping.", "Transfer to Prague Václav Havel Airport."));
        dailyPlan.add(day3);

        mock.put("dailyPlan", dailyPlan);
        return mock;
    }

    private Map<String, Object> getSydneyMock() {
        Map<String, Object> mock = new HashMap<>();
        mock.put("destination", "Sydney, Australia");
        mock.put("origin", "India");
        mock.put("lat", -33.8688);
        mock.put("lon", 151.2093);
        mock.put("travelerType", "Couple");
        mock.put("tripContext", "Leisure");
        mock.put("startDate", "2026-01-30");
        mock.put("budget", "10L");
        mock.put("currency", "INR");

        List<Map<String, String>> hotels = new ArrayList<>();
        hotels.add(Map.of("name", "Travelodge Hotel Sydney Wynyard", "description", "Centrally located, offering comfortable and practical accommodation close to public transport."));
        hotels.add(Map.of("name", "Ibis Sydney World Square", "description", "Modern hotel in the heart of Sydney, convenient for shopping."));
        mock.put("suggestedHotels", hotels);

        List<Map<String, Object>> dailyPlan = new ArrayList<>();
        
        Map<String, Object> day1 = new HashMap<>();
        day1.put("day", 1);
        day1.put("title", "Departure from India & Travel to Sydney");
        day1.put("activities", Arrays.asList("Depart from your city in India on a direct or connecting flight to Sydney.", "Overnight: Enjoy in-flight services and prepare for your arrival in Australia."));
        dailyPlan.add(day1);

        Map<String, Object> day2 = new HashMap<>();
        day2.put("day", 2);
        day2.put("title", "Sydney Arrival & Iconic Harbour Views");
        day2.put("activities", Arrays.asList("Arrive at Sydney Kingsford Smith Airport (SYD), clear immigration, and transfer to your hotel.", "Head to Circular Quay. Take in panoramic views of the Sydney Opera House and Sydney Harbour Bridge.", "Dinner at a restaurant in The Rocks."));
        dailyPlan.add(day2);

        Map<String, Object> day3 = new HashMap<>();
        day3.put("day", 3);
        day3.put("title", "Beach Experience & Departure");
        day3.put("activities", Arrays.asList("Take a bus or train to Bondi Beach. Enjoy a stroll along the iconic beach.", "Consider a short section of the Bondi to Coogee Coastal Walk.", "Return to your hotel, complete check-out formalities.", "Transfer to Sydney Kingsford Smith Airport (SYD) for your evening flight back to India."));
        dailyPlan.add(day3);

        mock.put("dailyPlan", dailyPlan);
        return mock;
    }
}