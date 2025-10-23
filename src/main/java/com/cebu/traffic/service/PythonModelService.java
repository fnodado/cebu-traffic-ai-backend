package com.cebu.traffic.service;

import com.cebu.traffic.model.TrafficPredictionRequest;
import com.cebu.traffic.model.TrafficPredictionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class PythonModelService {

    private static final Logger logger = LoggerFactory.getLogger(PythonModelService.class);

    private final RestTemplate restTemplate;

    @Value("${python.ai.service.url:http://localhost:5000}")
    private String pythonServiceUrl;

    public PythonModelService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public TrafficPredictionResponse getPredictionFromPythonModel(TrafficPredictionRequest request) {
        try {
            String endpoint = pythonServiceUrl + "/predict";
            logger.debug("Calling Python AI service at: {}", endpoint);

            // Prepare request body for Python service
            Map<String, Object> pythonRequest = new HashMap<>();
            pythonRequest.put("startLocation", request.getStartLocation());
            pythonRequest.put("endLocation", request.getEndLocation());
            pythonRequest.put("dayOfWeek", request.getDayOfWeek());
            pythonRequest.put("time", request.getTime());
            pythonRequest.put("weather", request.getWeather());

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create HTTP entity
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(pythonRequest, headers);

            // Make POST request to Python service
            ResponseEntity<Map> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            // Parse response from Python service
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                logger.debug("Received successful response from Python AI service");
                return parsePythonResponse(response.getBody());
            } else {
                logger.error("Python service returned invalid response with status: {}", response.getStatusCode());
                throw new RuntimeException("Python service returned invalid response");
            }

        } catch (ResourceAccessException e) {
            logger.error("Cannot connect to Python AI service at {}: {}", pythonServiceUrl, e.getMessage());
            throw new RuntimeException("Python AI service is not reachable: " + e.getMessage(), e);
        } catch (RestClientException e) {
            logger.error("Error calling Python AI service: {}", e.getMessage());
            throw new RuntimeException("Failed to connect to Python AI service: " + e.getMessage(), e);
        }
    }

    private TrafficPredictionResponse parsePythonResponse(Map<String, Object> pythonResponse) {
        try {
            String congestionLevel = (String) pythonResponse.get("congestion_level");
            String alternativeRoute = (String) pythonResponse.get("alternative_route");

            // Handle confidence as either Double or Integer
            Double confidence;
            Object confidenceObj = pythonResponse.get("confidence");
            if (confidenceObj instanceof Integer) {
                confidence = ((Integer) confidenceObj).doubleValue();
            } else {
                confidence = (Double) confidenceObj;
            }

            String message = (String) pythonResponse.get("message");

            return new TrafficPredictionResponse(congestionLevel, alternativeRoute, confidence, message);
        } catch (Exception e) {
            logger.error("Error parsing Python service response: {}", e.getMessage());
            throw new RuntimeException("Invalid response format from Python service", e);
        }
    }

    public boolean isPythonServiceAvailable() {
        try {
            String healthEndpoint = pythonServiceUrl + "/health";
            logger.debug("Checking Python AI service health at: {}", healthEndpoint);

            ResponseEntity<String> response = restTemplate.getForEntity(healthEndpoint, String.class);
            boolean isAvailable = response.getStatusCode() == HttpStatus.OK;

            if (isAvailable) {
                logger.debug("Python AI service is available and healthy");
            } else {
                logger.warn("Python AI service health check returned status: {}", response.getStatusCode());
            }

            return isAvailable;
        } catch (Exception e) {
            logger.warn("Python AI service is not available: {}", e.getMessage());
            return false;
        }
    }
}