package com.tripfactory.voice_planner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ImageController {

    @Autowired
    private BriaService briaService;

    @PostMapping("/visualize-outfit")
    public ResponseEntity<Map<String, String>> visualizeOutfit(@RequestBody Map<String, String> request) {
        String traveler = request.get("traveler");
        String outfit = request.get("outfit");
        String location = request.get("location");

        // Construct a descriptive prompt for the AI
        String prompt = String.format(
            "Full body photo of %s wearing %s standing at %s, travel photography style, natural lighting, high resolution", 
            traveler, outfit, location
        );

        System.out.println("🎨 Generating Image for: " + prompt);
        
        String imageUrl = briaService.generateImage(prompt);

        if (imageUrl.startsWith("Error")) {
            return ResponseEntity.status(500).body(Map.of("error", imageUrl));
        }

        return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
    }
}