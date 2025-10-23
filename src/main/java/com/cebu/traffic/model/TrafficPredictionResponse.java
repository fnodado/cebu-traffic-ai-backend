package com.cebu.traffic.model;

public class TrafficPredictionResponse {

    private String congestionLevel;
    private String alternativeRoute;
    private Double confidence;
    private String message;

    // Constructors
    public TrafficPredictionResponse() {}

    public TrafficPredictionResponse(String congestionLevel, String alternativeRoute,
                                     Double confidence, String message) {
        this.congestionLevel = congestionLevel;
        this.alternativeRoute = alternativeRoute;
        this.confidence = confidence;
        this.message = message;
    }

    // Getters and Setters
    public String getCongestionLevel() {
        return congestionLevel;
    }

    public void setCongestionLevel(String congestionLevel) {
        this.congestionLevel = congestionLevel;
    }

    public String getAlternativeRoute() {
        return alternativeRoute;
    }

    public void setAlternativeRoute(String alternativeRoute) {
        this.alternativeRoute = alternativeRoute;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}