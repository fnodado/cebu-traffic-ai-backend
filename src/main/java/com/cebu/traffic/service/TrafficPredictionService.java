package com.cebu.traffic.service;

import com.cebu.traffic.model.TrafficPredictionRequest;
import com.cebu.traffic.model.TrafficPredictionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class TrafficPredictionService {

    private static final Logger logger = LoggerFactory.getLogger(TrafficPredictionService.class);

    private final PythonModelService pythonModelService;

    // Common routes in Cebu with alternative routes
    private static final Map<String, String> ROUTE_ALTERNATIVES = new HashMap<>();

    static {
        ROUTE_ALTERNATIVES.put("Ayala-SM City", "Use Gorordo Avenue instead of Osmeña Boulevard");
        ROUTE_ALTERNATIVES.put("IT Park-Ayala", "Take Salinas Drive to avoid Escario Street");
        ROUTE_ALTERNATIVES.put("Mandaue-Cebu City", "Use Marcelo Fernan Bridge instead of Mandaue-Mactan Bridge");
        ROUTE_ALTERNATIVES.put("Talamban-IT Park", "Take Nasipit Road instead of Talamban Road");
        ROUTE_ALTERNATIVES.put("South Bus Terminal-North Bus Terminal", "Use V. Rama Avenue instead of N. Bacalso Avenue");
    }

    @Autowired
    public TrafficPredictionService(PythonModelService pythonModelService) {
        this.pythonModelService = pythonModelService;
    }

    public TrafficPredictionResponse predictTraffic(TrafficPredictionRequest request) {
        if (pythonModelService.isPythonServiceAvailable()) {
            try {
                logger.info("Python AI service is available. Calling Python model for prediction.");
                TrafficPredictionResponse response = pythonModelService.getPredictionFromPythonModel(request);
                logger.info("Successfully received prediction from Python AI service.");
                return response;
            } catch (Exception e) {
                logger.warn("Python AI service call failed: {}. Falling back to mock values.", e.getMessage());
                return getMockPrediction(request, true);
            }
        } else {
            logger.info("Python AI service is not available. Using mock prediction values.");
            return getMockPrediction(request, false);
        }
    }

    private TrafficPredictionResponse getMockPrediction(TrafficPredictionRequest request, boolean isFailover) {
        logger.debug("Generating mock prediction for route: {} to {}",
                request.getStartLocation(), request.getEndLocation());

        String congestionLevel = calculateCongestionLevel(request);
        String alternativeRoute = getAlternativeRoute(request, congestionLevel);
        Double confidence = calculateConfidence(request);
        String message = generateMessage(congestionLevel, request, isFailover);

        return new TrafficPredictionResponse(congestionLevel, alternativeRoute, confidence, message);
    }

    private String calculateCongestionLevel(TrafficPredictionRequest request) {
        String dayOfWeek = request.getDayOfWeek().toLowerCase();
        String time = request.getTime();
        String weather = request.getWeather().toLowerCase();

        double congestionScore = 0;

        // Day of week factor (0-30 points)
        if (dayOfWeek.equals("monday") || dayOfWeek.equals("friday")) {
            congestionScore += 30;
        } else if (dayOfWeek.equals("saturday") || dayOfWeek.equals("sunday")) {
            congestionScore += 15;
        } else {
            congestionScore += 20;
        }

        // Time factor (0-40 points)
        int hour = Integer.parseInt(time.split(":")[0]);
        if ((hour >= 7 && hour <= 9) || (hour >= 17 && hour <= 19)) {
            congestionScore += 40;
        } else if ((hour >= 11 && hour <= 13)) {
            congestionScore += 25;
        } else {
            congestionScore += 10;
        }

        // Weather factor (0-30 points)
        if (weather.contains("rain") || weather.contains("storm") || weather.contains("heavy rain")) {
            congestionScore += 30;
        } else if (weather.contains("cloudy") || weather.contains("drizzle")) {
            congestionScore += 15;
        } else {
            congestionScore += 5;
        }

        // Determine congestion level - CHANGED from Heavy/Moderate/Light to High/Medium/Low
        if (congestionScore >= 70) {
            return "High";
        } else if (congestionScore >= 45) {
            return "Medium";
        } else {
            return "Low";
        }
    }

    private String getAlternativeRoute(TrafficPredictionRequest request, String congestionLevel) {
        if ("Low".equals(congestionLevel)) {
            return "No alternative route needed";
        }

        String routeKey = request.getStartLocation() + "-" + request.getEndLocation();
        String alternative = ROUTE_ALTERNATIVES.get(routeKey);

        if (alternative != null) {
            return alternative;
        }

        return String.format("Consider alternative routes between %s and %s",
                request.getStartLocation(), request.getEndLocation());
    }

    private Double calculateConfidence(TrafficPredictionRequest request) {
        double baseConfidence = 0.60;

        if (request.getStartLocation() != null && request.getEndLocation() != null) {
            baseConfidence += 0.10;
        }

        if (request.getWeather() != null && !request.getWeather().isEmpty()) {
            baseConfidence += 0.05;
        }

        return Math.min(baseConfidence, 0.75);
    }

    private String generateMessage(String congestionLevel, TrafficPredictionRequest request, boolean isFailover) {
        String route = String.format("%s to %s", request.getStartLocation(), request.getEndLocation());
        String baseMessage;

        // CHANGED from Heavy/Moderate/Light to High/Medium/Low
        switch (congestionLevel) {
            case "High":
                baseMessage = String.format("High traffic expected on route from %s. Consider alternative routes or different timing.", route);
                break;
            case "Medium":
                baseMessage = String.format("Medium traffic on route from %s. Expect some delays.", route);
                break;
            case "Low":
                baseMessage = String.format("Traffic is flowing smoothly on route from %s.", route);
                break;
            default:
                baseMessage = "Traffic prediction completed.";
        }

        if (isFailover) {
            baseMessage += " (Using fallback prediction - AI service temporarily unavailable)";
        } else {
            baseMessage += " (Using simulated prediction - AI service not connected)";
        }

        return baseMessage;
    }
}