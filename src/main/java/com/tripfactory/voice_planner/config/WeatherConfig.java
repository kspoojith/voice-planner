package com.tripfactory.voice_planner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "weather")
public class WeatherConfig {
    
    private List<String> outdoorBlocking;
    private List<String> hotAvoid;
    private List<String> coldAvoid;

    public List<String> getOutdoorBlocking() {
        return outdoorBlocking;
    }

    public void setOutdoorBlocking(List<String> outdoorBlocking) {
        this.outdoorBlocking = outdoorBlocking;
    }

    public List<String> getHotAvoid() {
        return hotAvoid;
    }

    public void setHotAvoid(List<String> hotAvoid) {
        this.hotAvoid = hotAvoid;
    }

    public List<String> getColdAvoid() {
        return coldAvoid;
    }

    public void setColdAvoid(List<String> coldAvoid) {
        this.coldAvoid = coldAvoid;
    }
}
