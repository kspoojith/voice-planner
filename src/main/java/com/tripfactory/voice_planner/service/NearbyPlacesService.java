package com.tripfactory.voice_planner.service;

import com.tripfactory.voice_planner.client.OverpassPlacesClient;
import com.tripfactory.voice_planner.client.GeocodingClient;
import com.tripfactory.voice_planner.model.NearbyPlace;
import com.tripfactory.voice_planner.model.NearbyPlacesResponse;
import com.tripfactory.voice_planner.util.TravelerType;
import com.tripfactory.voice_planner.util.WeatherType;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NearbyPlacesService {

    private final OverpassPlacesClient placesClient;
    private final GeocodingClient geocodingClient;
    private final NearbyWeatherService nearbyWeatherService;
    private final RuleEngineService ruleEngineService;

    public NearbyPlacesService(
            OverpassPlacesClient placesClient,
            GeocodingClient geocodingClient,
            NearbyWeatherService nearbyWeatherService,
            RuleEngineService ruleEngineService
    ) {
        this.placesClient = placesClient;
        this.geocodingClient = geocodingClient;
        this.nearbyWeatherService = nearbyWeatherService;
        this.ruleEngineService = ruleEngineService;
    }

    public NearbyPlacesResponse findPlaces(double lat, double lng, String itineraryId) {
        WeatherType weather = nearbyWeatherService.getWeatherType(lat, lng);

        List<NearbyPlace> rawPlaces = placesClient.fetchNearbyPlaces(lat, lng);

        TravelerType travelerType = TravelerType.FAMILY; // TODO: fetch from itinerary

        List<NearbyPlace> filtered =
                ruleEngineService.applyRules(rawPlaces, travelerType, weather);

        return new NearbyPlacesResponse(filtered);
    }

    public NearbyPlacesResponse findCurrentLocationPlaces(double lat, double lng, String travelerType) {
        // Get current weather conditions
        WeatherType weather = nearbyWeatherService.getWeatherType(lat, lng);

        // Fetch places from Overpass API
        List<NearbyPlace> rawPlaces = placesClient.fetchNearbyPlaces(lat, lng);

        // Apply intelligent filtering based on weather and traveler type
        TravelerType type = TravelerType.from(travelerType);
        List<NearbyPlace> filtered = ruleEngineService.applyRules(rawPlaces, type, weather);

        return new NearbyPlacesResponse(filtered);
    }

    public NearbyPlacesResponse findPlacesByCity(String city, String travelerType) {
        // Get lat/lng from city name
        double[] latLng = geocodingClient.getLatLng(city);

        // Get weather
        WeatherType weather = nearbyWeatherService.getWeatherType(latLng[0], latLng[1]);

        // Fetch nearby places
        List<NearbyPlace> rawPlaces = placesClient.fetchNearbyPlaces(latLng[0], latLng[1]);

        // Apply rules
        TravelerType type = TravelerType.from(travelerType);
        List<NearbyPlace> filtered = ruleEngineService.applyRules(rawPlaces, type, weather);

        return new NearbyPlacesResponse(filtered);
    }
}
