package com.smarthome.temperature;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/temperature")
public class TemperatureController {

    private static final Logger log = LoggerFactory.getLogger(TemperatureController.class);

    /**
     * Get temperature data by location
     * Endpoint: GET /temperature?location={location}
     */
    @GetMapping
    public TemperatureResponse getTemperatureByLocation(@RequestParam String location) {
        log.info("Received request for temperature by location: {}", location);

        double temperature = generateRandomTemperature();
        String sensorId = "TEMP-" + location.toUpperCase().replace(" ", "-") + "-001";

        TemperatureResponse response = new TemperatureResponse(
            temperature,
            "celsius",
            Instant.now(),
            location,
            "active",
            sensorId,
            "temperature",
            "Temperature sensor at " + location
        );

        log.info("Returning temperature for location '{}': {} celsius (sensor_id: {})",
                 location, String.format("%.2f", temperature), sensorId);

        return response;
    }

    /**
     * Get temperature data by sensor ID
     * Endpoint: GET /temperature/{sensorId}
     */
    @GetMapping("/{sensorId}")
    public TemperatureResponse getTemperatureBySensorId(@PathVariable String sensorId) {
        log.info("Received request for temperature by sensor ID: {}", sensorId);

        double temperature = generateRandomTemperature();
        String location = extractLocationFromSensorId(sensorId);

        TemperatureResponse response = new TemperatureResponse(
            temperature,
            "celsius",
            Instant.now(),
            location,
            "active",
            sensorId,
            "temperature",
            "Temperature sensor with ID " + sensorId
        );

        log.info("Returning temperature for sensor '{}': {} celsius (location: {})",
                 sensorId, String.format("%.2f", temperature), location);

        return response;
    }

    /**
     * Generate random temperature value between -10 and 40 degrees Celsius
     */
    private double generateRandomTemperature() {
        return ThreadLocalRandom.current().nextDouble(-10.0, 40.0);
    }

    /**
     * Extract location from sensor ID (e.g., "TEMP-LIVING-ROOM-001" -> "living room")
     */
    private String extractLocationFromSensorId(String sensorId) {
        if (sensorId.startsWith("TEMP-")) {
            String[] parts = sensorId.substring(5).split("-");
            if (parts.length > 1) {
                StringBuilder location = new StringBuilder();
                for (int i = 0; i < parts.length - 1; i++) {
                    if (i > 0) location.append(" ");
                    location.append(parts[i].toLowerCase());
                }
                return location.toString();
            }
        }
        return "unknown";
    }
}
