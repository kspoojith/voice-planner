package com.tripfactory.voice_planner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "nearby")
public class NearbyConfig {

    private Search search;
    private Osm osm;

    public Search getSearch() {
        return search;
    }

    public void setSearch(Search search) {
        this.search = search;
    }

    public Osm getOsm() {
        return osm;
    }

    public void setOsm(Osm osm) {
        this.osm = osm;
    }

    public static class Search {
        private int radiusMeters;
        private int maxResults;

        public int getRadiusMeters() {
            return radiusMeters;
        }

        public void setRadiusMeters(int radiusMeters) {
            this.radiusMeters = radiusMeters;
        }

        public int getMaxResults() {
            return maxResults;
        }

        public void setMaxResults(int maxResults) {
            this.maxResults = maxResults;
        }
    }

    public static class Osm {
        private List<String> tags;
        private List<String> touristAmenities;
        private List<String> excludedAmenities;

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public List<String> getTouristAmenities() {
            return touristAmenities;
        }

        public void setTouristAmenities(List<String> touristAmenities) {
            this.touristAmenities = touristAmenities;
        }

        public List<String> getExcludedAmenities() {
            return excludedAmenities;
        }

        public void setExcludedAmenities(List<String> excludedAmenities) {
            this.excludedAmenities = excludedAmenities;
        }
    }
}
