package dev.ved.flight_streaming.controller;

import dev.ved.flight_streaming.service.FlightAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/live")
@RequiredArgsConstructor
public class LiveAnalyticsController {

    private final FlightAnalyticsService analyticsService;

    @GetMapping("/avg-delay")
    public Map<String, Double> getAvgDelayPerAirline() {
        return analyticsService.getAverageDelayPerAirline();
    }

    @GetMapping("/stats")
    public Map<String, Object> getLiveStats() {
        return analyticsService.getLiveStats();
    }
}
