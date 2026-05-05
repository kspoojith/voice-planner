package com.tripfactory.voice_planner.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import com.tripfactory.voice_planner.model.NearbyPlacesResponse;
import com.tripfactory.voice_planner.service.NearbyPlacesService;

@RestController
@RequestMapping("/api/nearby")
public class NearbyPlacesController {

    private final NearbyPlacesService nearbyPlacesService;

    public NearbyPlacesController(NearbyPlacesService nearbyPlacesService) {
        this.nearbyPlacesService = nearbyPlacesService;
    }

    @GetMapping("/places")
    public NearbyPlacesResponse findNearbyPlaces(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam String itineraryId
    ) {
        return nearbyPlacesService.findPlaces(lat, lng, itineraryId);
    }

    @GetMapping("/current-location")
    public NearbyPlacesResponse findNearbyPlacesCurrentLocation(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(required = false, defaultValue = "solo") String travelerType
    ) {
        return nearbyPlacesService.findCurrentLocationPlaces(lat, lng, travelerType);
    }

    @GetMapping("/by-city")
    public NearbyPlacesResponse findNearbyPlacesByCity(
            @RequestParam String city,
            @RequestParam(required = false, defaultValue = "solo") String travelerType
    ) {
        return nearbyPlacesService.findPlacesByCity(city, travelerType);
    }
}
