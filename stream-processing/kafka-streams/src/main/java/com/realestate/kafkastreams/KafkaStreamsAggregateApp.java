package com.realestate.kafkastreams;

import com.realestate.kafkastreams.model.RealEstateTransaction;
import com.realestate.kafkastreams.model.RealEstateTransactionAggregate;
import com.realestate.kafkastreams.serde.SerdeProvider;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;

import java.util.Properties;

/**
 * Kafka Streams application that aggregates real estate transaction data by city and property type.
 */
public class KafkaStreamsAggregateApp {

    private static final String SOURCE_TOPIC = "real_estate_transactions_source";
    private static final String TARGET_TOPIC = "real_estate_aggregate_kstreams";

    public static void main(String[] args) {
        // Configure Kafka Streams
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "real-estate-aggregate-app");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());

        // Create stream builder
        StreamsBuilder builder = new StreamsBuilder();

        // Create source stream with custom serdes
        KStream<String, RealEstateTransaction> source = builder.stream(
                SOURCE_TOPIC,
                Consumed.with(Serdes.String(), SerdeProvider.getJsonSerde(RealEstateTransaction.class)));

        // Map each transaction to an aggregate object (count by city and type)
        KStream<String, RealEstateTransactionAggregate> aggregated = source
                .map((key, transaction) -> {
                    // Normalize city to lowercase
                    String city = transaction.getCity() != null ? transaction.getCity().toLowerCase() : "unknown";
                    String type = transaction.getType() != null ? transaction.getType() : "unknown";
                    
                    // Create a key for grouping by city and type
                    String aggregateKey = RealEstateTransactionAggregate.aggregateKey(city, type);
                    
                    // Create an aggregate object with count 1
                    RealEstateTransactionAggregate aggregate = new RealEstateTransactionAggregate(
                            city, type, 1, transaction.getSourceTime());
                    
                    return KeyValue.pair(aggregateKey, aggregate);
                })
                // Group by the aggregate key
                .groupByKey()
                // Reduce to sum the counts
                .reduce((aggValue1, aggValue2) -> {
                    // Create a new aggregate with the sum of counts
                    return new RealEstateTransactionAggregate(
                            aggValue1.getCity(),
                            aggValue1.getType(),
                            aggValue1.getCount() + aggValue2.getCount(),
                            aggValue2.getSourceTime() // Use the most recent source time
                    );
                })
                // Convert back to a stream
                .toStream();

        // Write to target topic
        aggregated.to(
                TARGET_TOPIC,
                Produced.with(Serdes.String(), SerdeProvider.getJsonSerde(RealEstateTransactionAggregate.class)));

        // Build and start the streams
        KafkaStreams streams = new KafkaStreams(builder.build(), props);
        streams.start();

        // Add shutdown hook to gracefully close the streams application
        Runtime.getRuntime().addShutdownHook(new Thread(streams::close));
    }
}