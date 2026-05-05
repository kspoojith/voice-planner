package com.tripfactory.voice_planner;

import com.tripfactory.voice_planner.config.NearbyConfig;
import com.tripfactory.voice_planner.config.TravelerConfig;
import com.tripfactory.voice_planner.config.WeatherConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({NearbyConfig.class, WeatherConfig.class, TravelerConfig.class})
public class VoicePlannerApplication {

	public static void main(String[] args) {
		SpringApplication.run(VoicePlannerApplication.class, args);
	}

}
