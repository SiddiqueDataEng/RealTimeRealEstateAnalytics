# Stream Processing Components

This directory contains the stream processing components of the Real-Time Real Estate Analytics Platform. These components process real estate transaction data from Kafka in real-time using different stream processing frameworks.

## Overview

The platform implements stream processing using three different frameworks to demonstrate various approaches to real-time data processing:

1. **Apache Flink** - A distributed processing engine for stateful computations over unbounded and bounded data streams.
2. **Apache Kafka Streams** - A client library for building applications and microservices that process and analyze data stored in Kafka.
3. **Apache Spark Streaming** - A scalable, high-throughput, fault-tolerant stream processing system that supports both batch and stream processing.

## Directory Structure

```
stream-processing/
├── flink/                # Apache Flink applications
├── kafka-streams/        # Kafka Streams applications
└── spark/                # Apache Spark Streaming applications
```

## Common Processing Operations

Each stream processing implementation performs two main types of operations:

### Data Transformations

Transformation operations include:

- Normalizing city names to lowercase
- Converting state abbreviation "CA" to "California"
- Converting string values to appropriate numeric types
- Calculating price per square foot
- Categorizing properties by number of bedrooms

### Data Aggregations

Aggregation operations include:

- Grouping transactions by city and property type
- Counting the number of transactions for each group
- Maintaining the most recent source time for each group

## Kafka Topics

The stream processing applications use the following Kafka topics:

- **Input Topic**: `real_estate_transactions_source` - Raw real estate transaction data

- **Transformed Output Topics**:
  - `real_estate_transformed_flink` - Transformed data from Flink
  - `real_estate_transformed_kstreams` - Transformed data from Kafka Streams
  - `real_estate_transformed_spark` - Transformed data from Spark Streaming

- **Aggregated Output Topics**:
  - `real_estate_aggregate_flink` - Aggregated data from Flink
  - `real_estate_aggregate_kstreams` - Aggregated data from Kafka Streams
  - `real_estate_aggregate_spark` - Aggregated data from Spark Streaming

## Getting Started

Refer to the README.md file in each subdirectory for specific instructions on building and running each stream processing implementation.