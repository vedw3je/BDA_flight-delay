package dev.ved.flight_streaming.producer;
import dev.ved.flight_streaming.model.Flight;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlightProducer {

    private final KafkaTemplate<String, Flight> kafkaTemplate;
    private static final String TOPIC = "flights";

    public void sendFlight(Flight flight) {
        kafkaTemplate.send(TOPIC, flight);
        System.out.println("Produced flight: " + flight);
    }
}