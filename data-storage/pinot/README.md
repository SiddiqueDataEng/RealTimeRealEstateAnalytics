# Apache Pinot Integration for Real Estate Analytics

This module contains configuration files and instructions for setting up Apache Pinot as a real-time OLAP data store for the Real-Time Real Estate Analytics Platform.

## Overview

Apache Pinot is used in this platform to store and query real-time transformed real estate transaction data. It provides fast analytical queries on real-time data, making it ideal for dashboarding and analytics applications.

## Prerequisites

- Java 8 or higher
- Apache Pinot 0.10.0 or higher
- Apache Kafka (with the transformed data topics)

## Directory Structure

```
pinot/
├── config/
│   ├── schema/
│   │   ├── real_estate_transaction_flink_schema.json
│   │   ├── real_estate_transaction_kstreams_schema.json
│   │   └── real_estate_transaction_spark_schema.json
│   └── table/
│       ├── real_estate_transaction_flink_table.json
│       ├── real_estate_transaction_kstreams_table.json
│       └── real_estate_transaction_spark_table.json
└── scripts/
    └── setup_pinot.sh
```

## Installation

1. Download and extract Apache Pinot:

```bash
wget https://downloads.apache.org/pinot/apache-pinot-0.10.0/apache-pinot-0.10.0-bin.tar.gz
tar -xvf apache-pinot-0.10.0-bin.tar.gz
cd apache-pinot-0.10.0-bin
```

2. Start Pinot components:

```bash
# Start Zookeeper
bin/pinot-admin.sh StartZookeeper -zkPort 2181

# Start Pinot Controller
bin/pinot-admin.sh StartController -zkAddress localhost:2181 -controllerPort 9000

# Start Pinot Broker
bin/pinot-admin.sh StartBroker -zkAddress localhost:2181 -brokerPort 8000

# Start Pinot Server
bin/pinot-admin.sh StartServer -zkAddress localhost:2181 -serverPort 8001
```

## Schema and Table Configuration

The `config` directory contains schema and table configuration files for each stream processing framework (Flink, Kafka Streams, and Spark).

### Schema Configuration

The schema files define the structure of the data to be stored in Pinot, including:

- Dimension columns (categorical data like city, state, type)
- Metric columns (numerical data like price, beds, baths)
- Time column (for time-based queries)

### Table Configuration

The table configuration files define how Pinot should consume and store the data, including:

- Stream configuration (Kafka topic, decoder, etc.)
- Indexing configuration
- Segment configuration
- Replication configuration

## Setting Up Tables

To create a schema and table in Pinot, use the following commands:

```bash
# Add schema
bin/pinot-admin.sh AddSchema -schemaFile config/schema/real_estate_transaction_kstreams_schema.json -exec

# Add table
bin/pinot-admin.sh AddTable -tableConfigFile config/table/real_estate_transaction_kstreams_table.json -exec
```

Repeat for each stream processing framework as needed.

## Querying Data

Once data is flowing into Pinot, you can query it using the Pinot Query Console or via the REST API.

### Pinot Query Console

Access the Pinot Query Console at: http://localhost:9000

### Example Queries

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

Apache Pinot can be integrated with Apache Superset for visualization and dashboarding. See the Superset integration documentation for details.