package com.cebu.traffic.controller;

import com.cebu.traffic.model.TrafficPredictionRequest;
import com.cebu.traffic.model.TrafficPredictionResponse;
import com.cebu.traffic.service.TrafficPredictionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TrafficPredictionController {

    private final TrafficPredictionService trafficPredictionService;

    @Autowired
    public TrafficPredictionController(TrafficPredictionService trafficPredictionService) {
        this.trafficPredictionService = trafficPredictionService;
    }

    @GetMapping("/hello")
    public ResponseEntity<String> helloWorld() {
        return ResponseEntity.ok("Hello World");
    }

    @PostMapping("/predict")
    public ResponseEntity<TrafficPredictionResponse> predictTraffic(
            @Valid @RequestBody TrafficPredictionRequest request) {

        TrafficPredictionResponse response = trafficPredictionService.predictTraffic(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Cebu Traffic AI Backend");
        return ResponseEntity.ok(response);
    }

    // Exception handler for validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}