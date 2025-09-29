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

    // 1️⃣ Average Departure Delay per Airline
    @GetMapping("/avg-departure-delay")
    public Map<String, Double> getAvgDepartureDelayPerAirline() {
        List<Flight> flights = flightRepository.findAll();

        return flights.stream()
                .collect(Collectors.groupingBy(
                        Flight::getAirline,
                        Collectors.averagingInt(Flight::getDepartureDelay)
                ));
    }

    // 2️⃣ Average Arrival Delay per Airline
    @GetMapping("/avg-arrival-delay")
    public Map<String, Double> getAvgArrivalDelayPerAirline() {
        List<Flight> flights = flightRepository.findAll();

        return flights.stream()
                .collect(Collectors.groupingBy(
                        Flight::getAirline,
                        Collectors.averagingInt(Flight::getArrivalDelay)
                ));
    }

    // 3️⃣ Top 5 Airports with Highest Average Arrival Delay
    @GetMapping("/worst-airports")
    public Map<String, Double> getTopDelayedAirports() {
        List<Flight> flights = flightRepository.findAll();

        Map<String, Double> airportAvgDelay = flights.stream()
                .collect(Collectors.groupingBy(
                        Flight::getTo,
                        Collectors.averagingInt(Flight::getArrivalDelay)
                ));

        return airportAvgDelay.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    // 4️⃣ Flights delayed more than given minutes
    @GetMapping("/delayed-flights")
    public List<Flight> getFlightsDelayed(@RequestParam int minutes) {
        return flightRepository.findAll().stream()
                .filter(f -> f.getArrivalDelay() > minutes)
                .collect(Collectors.toList());
    }
}
