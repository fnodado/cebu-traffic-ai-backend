package com.cebu.traffic.model;

import jakarta.validation.constraints.NotBlank;

public class TrafficPredictionRequest {

    @NotBlank(message = "Start location is required")
    private String startLocation;

    @NotBlank(message = "End location is required")
    private String endLocation;

    @NotBlank(message = "Day of week is required")
    private String dayOfWeek;

    @NotBlank(message = "Time is required")
    private String time;

    @NotBlank(message = "Weather is required")
    private String weather;

    // Constructors
    public TrafficPredictionRequest() {}

    public TrafficPredictionRequest(String startLocation, String endLocation, String dayOfWeek,
                                    String time, String weather) {
        this.startLocation = startLocation;
        this.endLocation = endLocation;
        this.dayOfWeek = dayOfWeek;
        this.time = time;
        this.weather = weather;
    }

    // Getters and Setters
    public String getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(String startLocation) {
        this.startLocation = startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public void setEndLocation(String endLocation) {
        this.endLocation = endLocation;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getWeather() {
        return weather;
    }

    public void setWeather(String weather) {
        this.weather = weather;
    }
}