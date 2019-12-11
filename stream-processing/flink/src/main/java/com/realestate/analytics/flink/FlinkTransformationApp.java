package com.realestate.analytics.flink;

import com.realestate.analytics.flink.model.HouseType;
import com.realestate.analytics.flink.model.RealEstateTransaction;
import com.realestate.analytics.flink.model.RealEstateTransactionTransformed;
import com.realestate.analytics.flink.schemas.RealEstateTransactionDeserializationSchema;
import com.realestate.analytics.flink.schemas.RealEstateTransactionTransformedSerializationSchema;
import org.apache.commons.lang3.StringUtils;
import org.apache.flink.api.common.functions.MapFunction;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.connectors.kafka.FlinkKafkaConsumer;
import org.apache.flink.streaming.connectors.kafka.FlinkKafkaProducer;

import java.text.DecimalFormat;
import java.util.Properties;

/**
 * Flink application that reads real estate transaction data from Kafka,
 * transforms it, and writes the transformed data back to Kafka.
 */
public class FlinkTransformationApp {
    static DecimalFormat df = new DecimalFormat("0.00");
    
    public static void main(String[] args) throws Exception {
        // Set up the streaming execution environment
        final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        
        // Configure Kafka consumer properties
        Properties properties = new Properties();
        properties.setProperty("bootstrap.servers", "localhost:9092");
        properties.setProperty("group.id", "flink_transform");
        
        // Create Kafka consumer for real estate transactions
        FlinkKafkaConsumer<RealEstateTransaction> consumer = new FlinkKafkaConsumer<>(
                "real_estate_transactions_source", 
                new RealEstateTransactionDeserializationSchema(), 
                properties
        );
        consumer.setStartFromLatest();
        
        // Add Kafka source to the environment
        DataStream<RealEstateTransaction> stream = env.addSource(consumer);
        
        // Apply transformations to the data
        DataStream<RealEstateTransactionTransformed> outputStream =
                stream.map(new MapFunction<RealEstateTransaction, RealEstateTransactionTransformed>() {
            @Override
            public RealEstateTransactionTransformed map(RealEstateTransaction transaction) throws Exception {
                // Transform the real estate transaction data
                RealEstateTransactionTransformed transformed =
                        RealEstateTransactionTransformed.builder()
                        .street(transaction.getStreet())
                        .city(StringUtils.lowerCase(transaction.getCity()))
                        .zip(transaction.getZip())
                        .state("CA".equals(transaction.getState()) ? "California" : transaction.getState())
                        .beds(transaction.getBeds())
                        .baths(transaction.getBaths())
                        .sqft(transaction.getSqft())
                        .type(transaction.getType())
                        .saleDate(transaction.getSaleDate())
                        .price(transaction.getPrice())
                        .latitude(transaction.getLatitude())
                        .longitude(transaction.getLongitude())
                        .sourceTime(transaction.getSourceTime())
                        .pricePerSqft((Double)df.parse(df.format(transaction.getPrice()*1.0/transaction.getSqft())))
                        .houseType(calculateHouseType(transaction.getBeds()))
                        .build();
                
                return transformed;
            }
        });
        
        // Create Kafka producer for transformed data
        FlinkKafkaProducer<RealEstateTransactionTransformed> flinkKafkaProducer = 
                new FlinkKafkaProducer<>(
                "localhost:9092", 
                "real_estate_transformed_flink", 
                new RealEstateTransactionTransformedSerializationSchema()
        );
        
        // Add Kafka sink to the transformed data stream
        outputStream.addSink(flinkKafkaProducer);
        
        // Execute the Flink job
        env.execute("Real Estate Transformation with Flink");
    }

    /**
     * Categorizes properties based on the number of bedrooms
     * 
     * @param beds Number of bedrooms
     * @return House type category
     */
    private static HouseType calculateHouseType(Integer beds) {
        if(beds == null) {
            return HouseType.NA;
        }
        switch(beds) {
            case 0:
                return HouseType.NA;
            case 1:
                return HouseType.STUDIO;
            case 2:
                return HouseType.TWO_BHK;
            case 3:
                return HouseType.THREE_BHK;
            default:
                return HouseType.PENT_HOUSE;
        }
    }
}