package dev.ved.flight_streaming;

import dev.ved.flight_streaming.service.FlightService;
import org.apache.flink.shaded.zookeeper3.org.apache.zookeeper.server.admin.Command;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FlightStreamingApplication implements CommandLineRunner  {
	@Autowired
	private FlightService flightService;

	public static void main(String[] args) {
		SpringApplication.run(FlightStreamingApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		flightService.produceFlightsFromCSV("dataset.csv");
	}

}
