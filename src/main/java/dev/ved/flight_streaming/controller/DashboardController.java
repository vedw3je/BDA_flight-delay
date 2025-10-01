package dev.ved.flight_streaming.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    @GetMapping("/dashboard")
    public String dashboard() {
        return "analytics";
    }

    @GetMapping("/home")
    public String home() {
        return "index";
    }

    @GetMapping("/airline-performance")
    public String avgDeparture() {
        return "airline-performance";
    }

    @GetMapping("/airport-delays")
    public String worstAirports() {
        return "airport-delays";
    }

    @GetMapping("/weather-impact")
    public String weatherImpact() {
        return "weather-impact";
    }

    @GetMapping("/flight-volume")
    public String flightVolume() {
        return "flight-volume";
    }
}