package com.tripfactory.voice_planner.service;

import com.tripfactory.voice_planner.config.NearbyConfig;
import com.tripfactory.voice_planner.config.TravelerConfig;
import com.tripfactory.voice_planner.config.WeatherConfig;
import com.tripfactory.voice_planner.model.NearbyPlace;
import com.tripfactory.voice_planner.util.TravelerType;
import com.tripfactory.voice_planner.util.WeatherType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RuleEngineService {

    private final WeatherConfig weatherConfig;
    private final TravelerConfig travelerConfig;
    private final NearbyConfig nearbyConfig;

    public RuleEngineService(WeatherConfig weatherConfig, TravelerConfig travelerConfig, NearbyConfig nearbyConfig) {
        this.weatherConfig = weatherConfig;
        this.travelerConfig = travelerConfig;
        this.nearbyConfig = nearbyConfig;
    }

    public List<NearbyPlace> applyRules(
            List<NearbyPlace> places,
            TravelerType travelerType,
            WeatherType weather
    ) {
        return places.stream()
            .filter(place -> isAllowed(place, travelerType, weather))
            .collect(Collectors.toList());
    }

    private boolean isAllowed(
        NearbyPlace place,
        TravelerType travelerType,
        WeatherType weather
    ){
        String type = place.getType().toLowerCase();

        // 0️⃣ Filter out non-tourist places (CONFIG DRIVEN)
        if (nearbyConfig.getOsm().getExcludedAmenities() != null) {
            for (String excluded : nearbyConfig.getOsm().getExcludedAmenities()) {
                if (type.contains(excluded.toLowerCase())) {
                    return false; // Exclude banks, ATMs, police, schools, etc.
                }
            }
        }

        // Check if it's a tourist-relevant amenity
        if (type.contains("amenity")) {
            boolean isTouristAmenity = false;
            if (nearbyConfig.getOsm().getTouristAmenities() != null) {
                for (String touristAmenity : nearbyConfig.getOsm().getTouristAmenities()) {
                    if (type.contains(touristAmenity.toLowerCase())) {
                        isTouristAmenity = true;
                        break;
                    }
                }
            }
            // If it's an amenity but not in tourist list, exclude it
            if (!isTouristAmenity) {
                return false;
            }
        }

        // 1️⃣ Weather-based rules (CONFIG DRIVEN)
        if (weatherConfig.getOutdoorBlocking().contains(weather.name())) {
            // Avoid outdoor places during bad weather
            if (type.contains("park") || type.contains("beach") || 
                type.contains("outdoor") || type.contains("garden") ||
                type.contains("viewpoint") || type.contains("hiking") ||
                type.contains("stadium") || type.contains("campground")) {
                return false;
            }
        }

        // 2️⃣ Traveler type rules (CONFIG DRIVEN)
        double minRating = getMinRating(travelerType);
        if (place.getRating() < minRating) {
            return false;
        }

        // Check avoid and prefer types
        TravelerConfig.TravelerTypeConfig typeConfig = getTravelerTypeConfig(travelerType);
        if (typeConfig != null) {
            // Check avoid types
            if (typeConfig.getAvoidTypes() != null) {
                for (String avoidType : typeConfig.getAvoidTypes()) {
                    if (type.contains(avoidType)) {
                        return false;
                    }
                }
            }
            
            // Prefer certain types
            if (typeConfig.getPreferTypes() != null) {
                for (String preferType : typeConfig.getPreferTypes()) {
                    if (type.contains(preferType)) {
                        return true;
                    }
                }
            }
        }

        return true;
    }

    private TravelerConfig.TravelerTypeConfig getTravelerTypeConfig(TravelerType travelerType) {
        return switch (travelerType) {
            case FAMILY -> travelerConfig.getFamily();
            case SOLO -> travelerConfig.getSolo();
            case COUPLE -> travelerConfig.getCouple();
            case FRIENDS -> travelerConfig.getFriends();
            default -> null;
        };
    }

    private double getMinRating(TravelerType travelerType) {
        TravelerConfig.TravelerTypeConfig config = getTravelerTypeConfig(travelerType);
        return config != null ? config.getMinRating() : 3.5;
    }
}

