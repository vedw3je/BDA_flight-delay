package dev.ved.flight_streaming.controller;

import dev.ved.flight_streaming.model.Flight;
import dev.ved.flight_streaming.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class FlightAnalyticsController {

    private final FlightRepository flightRepository;

    // ✅ Average Departure Delay per Airline
    @GetMapping("/avg-departure-delay")
    public Map<String, Double> getAvgDepartureDelayPerAirline() {
        return flightRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Flight::getAirline,
                        Collectors.averagingInt(Flight::getDepartureDelay)
                ));
    }

    // ✅ Average Arrival Delay per Airline
    @GetMapping("/avg-arrival-delay")
    public Map<String, Double> getAvgArrivalDelayPerAirline() {
        return flightRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Flight::getAirline,
                        Collectors.averagingInt(Flight::getArrivalDelay)
                ));
    }

    // ✅ Top 5 Worst Airports (by Avg Arrival Delay)
    @GetMapping("/worst-airports")
    public Map<String, Double> getTopDelayedAirports() {
        return flightRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Flight::getTo,
                        Collectors.averagingInt(Flight::getArrivalDelay)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    // ✅ Flights delayed more than X minutes
    @GetMapping("/delayed-flights")
    public List<Flight> getFlightsDelayed(@RequestParam int minutes) {
        return flightRepository.findAll().stream()
                .filter(f -> f.getArrivalDelay() > minutes)
                .toList();
    }

    // 🔹 Total Flights per Airline
    @GetMapping("/flights-per-airline")
    public Map<String, Long> getFlightsPerAirline() {
        return flightRepository.findAll().stream()
                .collect(Collectors.groupingBy(Flight::getAirline, Collectors.counting()));
    }

    // 🔹 Average Distance per Airline
    @GetMapping("/avg-distance-airline")
    public Map<String, Double> getAvgDistancePerAirline() {
        return flightRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Flight::getAirline,
                        Collectors.averagingDouble(Flight::getDistance)
                ));
    }

    // 🔹 Weather impact on delays (Avg Arrival Delay per Weather Condition)
    @GetMapping("/weather-impact")
    public Map<String, Double> getWeatherImpactOnDelay() {
        return flightRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Flight::getWeather,
                        Collectors.averagingInt(Flight::getArrivalDelay)
                ));
    }
}
