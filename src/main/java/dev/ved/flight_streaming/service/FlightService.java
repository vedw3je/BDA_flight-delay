package dev.ved.flight_streaming.service;



import dev.ved.flight_streaming.model.Flight;
import dev.ved.flight_streaming.producer.FlightProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightProducer flightProducer;

    public void produceFlightsFromCSV(String csvFilePath) {
        try (BufferedReader br = new BufferedReader( new InputStreamReader(
                new ClassPathResource(csvFilePath).getInputStream()))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Flight flight = new Flight(
                        null,
                        data[0], // From
                        data[1], // To
                        data[2], // Airline
                        Integer.parseInt(data[3]), // Departure Delay
                        Integer.parseInt(data[4]), // Arrival Delay
                        Double.parseDouble(data[5]), // Distance
                        Double.parseDouble(data[6]), // Airline Rating
                        Double.parseDouble(data[7]), // Airport Rating
                        data[8]  // Weather
                );
                flightProducer.sendFlight(flight);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
