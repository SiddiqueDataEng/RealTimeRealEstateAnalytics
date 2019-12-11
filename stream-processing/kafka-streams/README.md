# Kafka Streams Processing for Real Estate Analytics

This module contains Kafka Streams applications for processing real estate transaction data in real-time.

## Overview

The Kafka Streams applications in this module perform two main functions:

1. **Data Transformation** - Transforms raw real estate transaction data by normalizing fields, converting data types, and adding derived fields.
2. **Data Aggregation** - Aggregates real estate transaction data by city and property type to provide counts of transactions.

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- Apache Kafka 3.x running locally or accessible via network

## Project Structure

```
src/main/java/com/realestate/kafkastreams/
├── KafkaStreamsTransformApp.java    # Transformation application
├── KafkaStreamsAggregateApp.java    # Aggregation application
├── model/                           # Data models
│   ├── HouseType.java               # Enum for house types
│   ├── RealEstateTransaction.java   # Source data model
│   ├── RealEstateTransactionTransformed.java  # Transformed data model
│   └── RealEstateTransactionAggregate.java    # Aggregated data model
└── serde/                           # Serialization/Deserialization
    ├── JsonPOJOSerializer.java      # JSON serializer
    ├── JsonPOJODeserializer.java    # JSON deserializer
    └── SerdeProvider.java           # Utility for creating Serdes
```

## Building the Applications

To build the applications, run:

```bash
mvn clean package
```

This will create a JAR file with dependencies in the `target` directory.

## Running the Applications

### Transformation Application

To run the transformation application:

```bash
java -cp target/kafka-streams-processing-1.0-SNAPSHOT-jar-with-dependencies.jar com.realestate.kafkastreams.KafkaStreamsTransformApp
```

Alternatively, you can build and run using the transform profile:

```bash
mvn clean package -P transform
java -jar target/kafka-streams-processing-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### Aggregation Application

To run the aggregation application:

```bash
java -cp target/kafka-streams-processing-1.0-SNAPSHOT-jar-with-dependencies.jar com.realestate.kafkastreams.KafkaStreamsAggregateApp
```

Alternatively, you can build and run using the aggregate profile:

```bash
mvn clean package -P aggregate
java -jar target/kafka-streams-processing-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Kafka Topics

The applications use the following Kafka topics:

- **Input Topic**: `real_estate_transactions_source` - Raw real estate transaction data
- **Transformed Output Topic**: `real_estate_transformed_kstreams` - Transformed real estate transaction data
- **Aggregated Output Topic**: `real_estate_aggregate_kstreams` - Aggregated real estate transaction data

## Data Transformations

The transformation application performs the following operations:

1. Converts city names to lowercase
2. Converts state abbreviation "CA" to "California"
3. Converts string values to appropriate numeric types
4. Calculates price per square foot
5. Categorizes properties by number of bedrooms

## Data Aggregations

The aggregation application performs the following operations:

1. Groups transactions by city and property type
2. Counts the number of transactions for each group
3. Maintains the most recent source time for each group

## Configuration

By default, the applications connect to Kafka at `localhost:9092`. To change this, modify the `BOOTSTRAP_SERVERS_CONFIG` property in the application code.