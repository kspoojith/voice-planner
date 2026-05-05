package com.tripfactory.voice_planner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "traveler")
public class TravelerConfig {
    
    private TravelerTypeConfig family;
    private TravelerTypeConfig solo;
    private TravelerTypeConfig couple;
    private TravelerTypeConfig friends;

    public TravelerTypeConfig getFamily() {
        return family;
    }

    public void setFamily(TravelerTypeConfig family) {
        this.family = family;
    }

    public TravelerTypeConfig getSolo() {
        return solo;
    }

    public void setSolo(TravelerTypeConfig solo) {
        this.solo = solo;
    }

    public TravelerTypeConfig getCouple() {
        return couple;
    }

    public void setCouple(TravelerTypeConfig couple) {
        this.couple = couple;
    }

    public TravelerTypeConfig getFriends() {
        return friends;
    }

    public void setFriends(TravelerTypeConfig friends) {
        this.friends = friends;
    }

    public static class TravelerTypeConfig {
        private double minRating;
        private List<String> avoidTypes;
        private List<String> preferTypes;

        public double getMinRating() {
            return minRating;
        }

        public void setMinRating(double minRating) {
            this.minRating = minRating;
        }

        public List<String> getAvoidTypes() {
            return avoidTypes;
        }

        public void setAvoidTypes(List<String> avoidTypes) {
            this.avoidTypes = avoidTypes;
        }

        public List<String> getPreferTypes() {
            return preferTypes;
        }

        public void setPreferTypes(List<String> preferTypes) {
            this.preferTypes = preferTypes;
        }
    }
}
