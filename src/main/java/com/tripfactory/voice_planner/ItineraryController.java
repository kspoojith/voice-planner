package com.tripfactory.voice_planner;

import com.tripfactory.voice_planner.rules.PackingItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*") 
public class ItineraryController {

    @Autowired
    private AiService aiService;

    @Autowired
    private PackingService packingService; 

    @Autowired
    private AttireService attireService; 

    @PostMapping("/generate-itinerary")
    public ResponseEntity<Map<String, Object>> generate(@RequestBody ItineraryRequest request) {
        System.out.println("User said: " + request.getText());
        
        
        Map<String, Object> finalItinerary = aiService.extractIntent(request.getText());
        
        return ResponseEntity.ok(finalItinerary);
    }

    @PostMapping("/generate-packing-list")
    public ResponseEntity<Map<String, List<PackingItem>>> generatePacking(@RequestBody Map<String, Object> tripData) {
        System.out.println("Generating packing list for: " + tripData.get("destination"));
        Map<String, List<PackingItem>> packingList = packingService.generateSmartList(tripData);
        return ResponseEntity.ok(packingList);
    }

    @PostMapping("/suggest-attire")
    public ResponseEntity<Map<String, Object>> suggestAttire(@RequestBody Map<String, Object> tripData) {
        System.out.println("👗 Received Request for Grok/Llama Attire Generation...");
        Map<String, Object> response = attireService.generateAttireWithAI(tripData);
        return ResponseEntity.ok(response);
    }
}