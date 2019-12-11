package com.realestate.kafkastreams;

import com.realestate.kafkastreams.model.HouseType;
import com.realestate.kafkastreams.model.RealEstateTransaction;
import com.realestate.kafkastreams.model.RealEstateTransactionTransformed;
import com.realestate.kafkastreams.serde.SerdeProvider;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;

import java.util.Properties;

/**
 * Kafka Streams application that transforms real estate transaction data.
 * 
 * Transformations include:
 * - Converting city names to lowercase
 * - Converting state abbreviation "CA" to "California"
 * - Converting string values to appropriate numeric types
 * - Calculating price per square foot
 * - Categorizing properties by number of bedrooms
 */
public class KafkaStreamsTransformApp {

    private static final String SOURCE_TOPIC = "real_estate_transactions_source";
    private static final String TARGET_TOPIC = "real_estate_transformed_kstreams";

    public static void main(String[] args) {
        // Configure Kafka Streams
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "real-estate-transform-app");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());

        // Create stream builder
        StreamsBuilder builder = new StreamsBuilder();

        // Create source stream with custom serdes
        KStream<String, RealEstateTransaction> source = builder.stream(
                SOURCE_TOPIC,
                Consumed.with(Serdes.String(), SerdeProvider.getJsonSerde(RealEstateTransaction.class)));

        // Transform the data
        KStream<String, RealEstateTransactionTransformed> transformed = source.mapValues(transaction -> {
            RealEstateTransactionTransformed transformedTransaction = new RealEstateTransactionTransformed();
            
            // Copy basic fields
            transformedTransaction.setStreet(transaction.getStreet());
            transformedTransaction.setCity(transaction.getCity() != null ? transaction.getCity().toLowerCase() : null);
            transformedTransaction.setZip(transaction.getZip());
            
            // Transform state (CA to California)
            if ("CA".equals(transaction.getState())) {
                transformedTransaction.setState("California");
            } else {
                transformedTransaction.setState(transaction.getState());
            }
            
            // Convert string values to appropriate types
            try {
                transformedTransaction.setBeds(Integer.parseInt(transaction.getBeds()));
            } catch (NumberFormatException e) {
                transformedTransaction.setBeds(0);
            }
            
            try {
                transformedTransaction.setBaths(Double.parseDouble(transaction.getBaths()));
            } catch (NumberFormatException e) {
                transformedTransaction.setBaths(0.0);
            }
            
            try {
                transformedTransaction.setSqft(Integer.parseInt(transaction.getSqft()));
            } catch (NumberFormatException e) {
                transformedTransaction.setSqft(0);
            }
            
            transformedTransaction.setType(transaction.getType());
            transformedTransaction.setSaleDate(transaction.getSaleDate());
            
            try {
                transformedTransaction.setPrice(Integer.parseInt(transaction.getPrice()));
            } catch (NumberFormatException e) {
                transformedTransaction.setPrice(0);
            }
            
            try {
                transformedTransaction.setLatitude(Double.parseDouble(transaction.getLatitude()));
            } catch (NumberFormatException e) {
                transformedTransaction.setLatitude(0.0);
            }
            
            try {
                transformedTransaction.setLongitude(Double.parseDouble(transaction.getLongitude()));
            } catch (NumberFormatException e) {
                transformedTransaction.setLongitude(0.0);
            }
            
            // Calculate price per square foot
            if (transformedTransaction.getSqft() > 0) {
                transformedTransaction.setPricePerSqft((double) transformedTransaction.getPrice() / transformedTransaction.getSqft());
            } else {
                transformedTransaction.setPricePerSqft(0.0);
            }
            
            // Categorize house type based on number of beds
            int beds = transformedTransaction.getBeds();
            if (beds == 0) {
                transformedTransaction.setHouseType(HouseType.STUDIO);
            } else if (beds == 1) {
                transformedTransaction.setHouseType(HouseType.ONE_BED);
            } else if (beds == 2) {
                transformedTransaction.setHouseType(HouseType.TWO_BED);
            } else if (beds == 3) {
                transformedTransaction.setHouseType(HouseType.THREE_BED);
            } else if (beds >= 4) {
                transformedTransaction.setHouseType(HouseType.FOUR_PLUS_BED);
            } else {
                transformedTransaction.setHouseType(HouseType.UNKNOWN);
            }
            
            // Set source time
            transformedTransaction.setSourceTime(transaction.getSourceTime());
            
            return transformedTransaction;
        });

        // Write to target topic
        transformed.to(
                TARGET_TOPIC,
                Produced.with(Serdes.String(), SerdeProvider.getJsonSerde(RealEstateTransactionTransformed.class)));

        // Build and start the streams
        KafkaStreams streams = new KafkaStreams(builder.build(), props);
        streams.start();

        // Add shutdown hook to gracefully close the streams application
        Runtime.getRuntime().addShutdownHook(new Thread(streams::close));
    }
}