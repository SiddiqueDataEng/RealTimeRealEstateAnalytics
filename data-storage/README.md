# Data Storage Components

This directory contains the data storage components of the Real-Time Real Estate Analytics Platform. These components store and provide query capabilities for the processed real estate transaction data.

## Overview

The platform uses two different OLAP (Online Analytical Processing) data stores to demonstrate various approaches to real-time data storage and querying:

1. **Apache Pinot** - A real-time distributed OLAP datastore designed to answer OLAP queries with low latency.
2. **Apache Druid** - A high-performance, real-time analytics database designed for fast slice-and-dice analytics on large data sets.

## Directory Structure

```
data-storage/
├── pinot/                # Apache Pinot configuration and setup
│   ├── config/           # Schema and table configurations
│   │   ├── schema/       # Pinot schema definitions
│   │   └── table/        # Pinot table configurations
│   └── scripts/          # Setup and management scripts
└── druid/                # Apache Druid configuration and setup
    ├── config/           # Supervisor and security configurations
    │   ├── supervisor/   # Kafka ingestion supervisor specs
    │   └── security/     # Druid security configuration
    └── scripts/          # Setup and management scripts
```

## Common Features

Both Apache Pinot and Apache Druid provide:

1. **Real-time ingestion** from Kafka topics
2. **Fast analytical queries** on real-time data
3. **SQL-like query language** for data exploration
4. **Integration with visualization tools** like Apache Superset
5. **Scalability** for handling large volumes of data

## Data Flow

The data flows from the stream processing components to the data storage components as follows:

1. Stream processing applications (Flink, Kafka Streams, Spark) transform and aggregate real estate transaction data
2. Processed data is published to Kafka topics
3. Pinot and Druid consume data from these Kafka topics in real-time
4. Data is indexed and stored for fast querying
5. Visualization tools like Superset connect to Pinot and Druid for dashboarding

## Getting Started

Refer to the README.md file in each subdirectory for specific instructions on setting up and using each data storage component.

## Example Queries

Both Pinot and Druid support SQL-like queries for data exploration. Here are some example queries that work on both platforms:

```sql
-- Get average price by city
SELECT city, AVG(price) as avg_price
FROM real_estate_transaction_kstreams
GROUP BY city
ORDER BY avg_price DESC
LIMIT 10

-- Get count of transactions by property type
SELECT type, COUNT(*) as transaction_count
FROM real_estate_transaction_kstreams
GROUP BY type
ORDER BY transaction_count DESC

-- Get average price per square foot by house type
SELECT house_type, AVG(price_per_sqft) as avg_price_per_sqft
FROM real_estate_transaction_kstreams
GROUP BY house_type
ORDER BY avg_price_per_sqft DESC
```

## Integration with Superset

Both Pinot and Druid can be integrated with Apache Superset for visualization and dashboarding. See the Superset integration documentation in the visualization directory for details.