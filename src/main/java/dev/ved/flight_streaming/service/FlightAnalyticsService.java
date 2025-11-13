package dev.ved.flight_streaming.service;



import dev.ved.flight_streaming.model.Flight;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class FlightAnalyticsService {

    // For each airline, keep sum of delays and total count
    private final Map<String, AtomicLong> totalDelays = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> flightCounts = new ConcurrentHashMap<>();

    // For live stats
    private final AtomicLong totalFlights = new AtomicLong();
    private final AtomicLong totalArrivalDelay = new AtomicLong();

    public void updateStats(Flight flight) {
        String airline = flight.getAirline();
        totalDelays.computeIfAbsent(airline, k -> new AtomicLong()).addAndGet(flight.getArrivalDelay());
        flightCounts.computeIfAbsent(airline, k -> new AtomicInteger()).incrementAndGet();

        totalFlights.incrementAndGet();
        totalArrivalDelay.addAndGet(flight.getArrivalDelay());
    }

    public Map<String, Double> getAverageDelayPerAirline() {
        Map<String, Double> result = new ConcurrentHashMap<>();
        totalDelays.forEach((airline, totalDelay) -> {
            int count = flightCounts.get(airline).get();
            result.put(airline, totalDelay.doubleValue() / count);
        });
        return result;
    }

    public Map<String, Object> getLiveStats() {
        double avgDelay = totalFlights.get() == 0 ? 0 :
                (double) totalArrivalDelay.get() / totalFlights.get();

        return Map.of(
                "totalFlights", totalFlights.get(),
                "averageDelay", avgDelay,
                "airlineCount", flightCounts.size()
        );
    }
}
