# Spark Streaming Processing for Real Estate Analytics

This module contains Apache Spark Streaming applications for processing real estate transaction data in real-time.

## Overview

The Spark Streaming applications in this module perform two main functions:

1. **Data Transformation** - Transforms raw real estate transaction data by normalizing fields, converting data types, and adding derived fields.
2. **Data Aggregation** - Aggregates real estate transaction data by city and property type to provide counts of transactions.

## Prerequisites

- Java 8 or higher
- Scala 2.12 or higher
- Apache Spark 3.x
- SBT or Maven for building
- Apache Kafka 3.x running locally or accessible via network

## Project Structure

```
src/main/scala/com/realestate/sparkstreaming/
├── SparkTransformDemo.scala     # Transformation application
├── SparkAggregateDemo.scala     # Aggregation application
└── RealEstateInputSchema.scala  # Schema definition for input data
```

## Building the Applications

### Using SBT

To build the applications using SBT, run:

```bash
sbt clean assembly
```

This will create a JAR file in the `target/scala-2.12` directory.

### Using Maven

To build the applications using Maven, run:

```bash
mvn clean package
```

This will create a JAR file in the `target` directory.

## Running the Applications

### Transformation Application

To run the transformation application:

```bash
spark-submit \
  --class com.realestate.sparkstreaming.SparkTransformDemo \
  --master local[*] \
  target/scala-2.12/spark-streaming-assembly-1.0.jar
```

### Aggregation Application

To run the aggregation application:

```bash
spark-submit \
  --class com.realestate.sparkstreaming.SparkAggregateDemo \
  --master local[*] \
  target/scala-2.12/spark-streaming-assembly-1.0.jar
```

## Kafka Topics

The applications use the following Kafka topics:

- **Input Topic**: `real_estate_transactions_source` - Raw real estate transaction data
- **Transformed Output Topic**: `real_estate_transformed_spark` - Transformed real estate transaction data
- **Aggregated Output Topic**: `real_estate_aggregate_spark` - Aggregated real estate transaction data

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

By default, the applications connect to Kafka at `localhost:9092`. To change this, modify the Kafka bootstrap servers configuration in the application code.

## Dependencies

The applications depend on the following libraries:

- Apache Spark Core and Spark SQL
- Spark Structured Streaming
- Spark Kafka integration
- Kafka Clients