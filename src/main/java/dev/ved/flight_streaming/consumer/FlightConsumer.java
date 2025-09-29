package dev.ved.flight_streaming.consumer;

import dev.ved.flight_streaming.model.Flight;
import dev.ved.flight_streaming.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlightConsumer {

    private final FlightRepository flightRepository;

    @KafkaListener(topics = "flights", groupId = "flight-group")
    public void consumeFlight(Flight flight) {
        System.out.println("Consumed flight: " + flight);
        flightRepository.save(flight); // Save to MongoDB
    }
}