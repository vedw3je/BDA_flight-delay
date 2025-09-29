package dev.ved.flight_streaming.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "flights")
public class Flight {
    @Id
    private String id;

    private String from;
    private String to;
    private String airline;
    private int departureDelay;
    private int arrivalDelay;
    private double distance;
    private double airlineRating;
    private double airportRating;
    private String weather;
}