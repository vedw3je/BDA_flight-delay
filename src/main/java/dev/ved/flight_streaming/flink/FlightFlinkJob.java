//package dev.ved.flight_streaming.flink;
//
//import com.mongodb.client.MongoClients;
//import com.mongodb.client.MongoCollection;
//import com.mongodb.client.MongoDatabase;
//import org.apache.flink.api.common.eventtime.WatermarkStrategy;
//import org.apache.flink.api.common.functions.RichMapFunction;
//import org.apache.flink.connector.kafka.source.KafkaSource;
//import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
//import org.apache.flink.streaming.api.datastream.DataStream;
//import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
//import org.bson.Document;
//
//import java.time.Duration;
//
//public class FlightFlinkJob {
//    public static void main(String[] args) throws Exception {
//        // Flink environment
//        final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
//
//        // Kafka Source (new API, works with Java 21)
//        KafkaSource<String> source = KafkaSource.<String>builder()
//                .setBootstrapServers("localhost:9092")
//                .setTopics("flights")
//                .setGroupId("flink-flight-group")
//                .setStartingOffsets(OffsetsInitializer.earliest())
//                .setValueOnlyDeserializer(new org.apache.flink.api.common.serialization.SimpleStringSchema())
//                .build();
//
//        // Stream from Kafka
//        DataStream<String> stream = env.fromSource(
//                source,
//                WatermarkStrategy.noWatermarks(),
//                "Kafka Flights Source"
//        );
//
//        // Process data
//        stream
//                .map(line -> {
//                    // Clean JSON (assuming producer sends JSON)
//                    // Example: {"from":"DEL","to":"BOM","airline":"AirIndia","depDelay":5,"arrDelay":10}
//                    String[] parts = line.replaceAll("[{}\"]", "").split(",");
//                    String airline = parts[2].split(":")[1].trim();
//                    int arrDelay = Integer.parseInt(parts[4].split(":")[1].trim());
//                    return airline + "," + arrDelay;
//                })
//                .keyBy(value -> value.split(",")[0]) // group by airline
//                .map(new RichMapFunction<String, String>() {
//                    private int total = 0;
//                    private int count = 0;
//
//                    private transient MongoCollection<Document> collection;
//
//                    @Override
//                    public void open(org.apache.flink.configuration.Configuration parameters) {
//                        String connectionString = "mongodb://localhost:27017"; // replace with Atlas URI if needed
//                        var client = MongoClients.create(connectionString);
//                        MongoDatabase db = client.getDatabase("flightdelay");
//                        collection = db.getCollection("avgDelays");
//                    }
//
//                    @Override
//                    public String map(String value) {
//                        String[] vals = value.split(",");
//                        String airline = vals[0];
//                        int delay = Integer.parseInt(vals[1]);
//
//                        total += delay;
//                        count++;
//                        double avg = (double) total / count;
//
//                        // Upsert into MongoDB (avoid duplicates)
//                        Document query = new Document("airline", airline);
//                        Document update = new Document("$set", new Document("avgArrivalDelay", avg)
//                                .append("records", count));
//
//                        collection.updateOne(query, update, new com.mongodb.client.model.UpdateOptions().upsert(true));
//
//                        return "Airline: " + airline + " | Avg Delay: " + avg;
//                    }
//                })
//                .print();
//
//        env.execute("Flight Delay Streaming Analysis with MongoDB (Java 21)");
//    }
//}
