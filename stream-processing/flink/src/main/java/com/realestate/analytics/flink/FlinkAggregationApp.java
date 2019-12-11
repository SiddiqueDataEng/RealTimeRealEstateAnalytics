package com.realestate.analytics.flink;

import com.realestate.analytics.flink.model.RealEstateTransaction;
import com.realestate.analytics.flink.model.RealEstateTransactionAggregate;
import com.realestate.analytics.flink.schemas.RealEstateTransactionAggregateSerializationSchema;
import com.realestate.analytics.flink.schemas.RealEstateTransactionDeserializationSchema;
import org.apache.flink.api.common.functions.MapFunction;
import org.apache.flink.api.common.functions.ReduceFunction;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.connectors.kafka.FlinkKafkaConsumer;
import org.apache.flink.streaming.connectors.kafka.FlinkKafkaProducer;

import java.util.Properties;

/**
 * Flink application that reads real estate transaction data from Kafka,
 * aggregates it by city and property type, and writes the aggregated data back to Kafka.
 */
public class FlinkAggregationApp {
    public static void main(String[] args) throws Exception {
        // Set up the streaming execution environment
        final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        
        // Configure Kafka consumer properties
        Properties properties = new Properties();
        properties.setProperty("bootstrap.servers", "localhost:9092");
        properties.setProperty("group.id", "flink_aggregate");
        
        // Create Kafka consumer for real estate transactions
        FlinkKafkaConsumer<RealEstateTransaction> consumer = new FlinkKafkaConsumer<>(
                "real_estate_transactions_source", 
                new RealEstateTransactionDeserializationSchema(), 
                properties
        );
        consumer.setStartFromLatest();
        
        // Add Kafka source to the environment
        DataStream<RealEstateTransaction> stream = env.addSource(consumer);
        
        // Map transactions to aggregation objects and perform aggregation
        DataStream<RealEstateTransactionAggregate> outputStream = stream
                // Map each transaction to an aggregate object with count=1
                .map(new MapFunction<RealEstateTransaction, RealEstateTransactionAggregate>() {
                    @Override
                    public RealEstateTransactionAggregate map(RealEstateTransaction transaction) throws Exception {
                        return new RealEstateTransactionAggregate(
                                transaction.getCity(),
                                transaction.getType(), 
                                1L, 
                                transaction.getSourceTime()
                        );
                    }
                })
                // Group by city and property type
                .keyBy(RealEstateTransactionAggregate::aggregateKey)
                // Reduce by summing the counts and keeping the latest timestamp
                .reduce(new ReduceFunction<RealEstateTransactionAggregate>() {
                    @Override
                    public RealEstateTransactionAggregate reduce(RealEstateTransactionAggregate a1, RealEstateTransactionAggregate a2) throws Exception {
                        return new RealEstateTransactionAggregate(
                                a1.getCity(), 
                                a1.getType(), 
                                a1.getCount() + a2.getCount(),
                                Math.max(a1.getSourceTime(), a2.getSourceTime())
                        );
                    }
                });
        
        // Create Kafka producer for aggregated data
        FlinkKafkaProducer<RealEstateTransactionAggregate> flinkKafkaProducer = 
                new FlinkKafkaProducer<>(
                "localhost:9092", 
                "real_estate_aggregate_flink", 
                new RealEstateTransactionAggregateSerializationSchema()
        );
        
        // Add Kafka sink to the aggregated data stream
        outputStream.addSink(flinkKafkaProducer);
        
        // Execute the Flink job
        env.execute("Real Estate Aggregation with Flink");
    }
}