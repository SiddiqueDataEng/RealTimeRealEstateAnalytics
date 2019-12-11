# Apache Druid Integration for Real Estate Analytics

This module contains configuration files and instructions for setting up Apache Druid as a real-time OLAP data store for the Real-Time Real Estate Analytics Platform.

## Overview

Apache Druid is used in this platform to store and query real-time transformed real estate transaction data. It provides fast analytical queries on real-time data, making it ideal for dashboarding and analytics applications.

## Prerequisites

- Java 8 or higher
- Apache Druid 0.23.0 or higher
- Apache Kafka (with the transformed data topics)

## Directory Structure

```
druid/
├── config/
│   ├── supervisor/
│   │   ├── real_estate_transaction_flink_supervisor.json
│   │   ├── real_estate_transaction_kstreams_supervisor.json
│   │   └── real_estate_transaction_spark_supervisor.json
│   └── security/
│       └── druid-basic-security.json
└── scripts/
    └── setup_druid.sh
```

## Installation

1. Download and extract Apache Druid:

```bash
wget https://downloads.apache.org/druid/0.23.0/apache-druid-0.23.0-bin.tar.gz
tar -xvf apache-druid-0.23.0-bin.tar.gz
cd apache-druid-0.23.0
```

2. Start Druid in micro-quickstart mode:

```bash
bin/start-micro-quickstart
```

## Ingestion Configuration

The `config/supervisor` directory contains supervisor specifications for ingesting data from Kafka topics for each stream processing framework (Flink, Kafka Streams, and Spark).

These specifications define:

- The Kafka topic to consume from
- The data format (JSON)
- The schema of the data
- Aggregation and rollup configuration
- Segment granularity and retention

## Setting Up Ingestion

To start ingesting data from Kafka into Druid, use the Druid console or the REST API:

### Using the Druid Console

1. Access the Druid Console at: http://localhost:8888
2. Navigate to "Load Data" > "Submit Supervisor"
3. Paste the contents of the supervisor specification file
4. Click "Submit"

### Using the REST API

```bash
curl -X POST -H "Content-Type: application/json" \
  -d @config/supervisor/real_estate_transaction_kstreams_supervisor.json \
  http://localhost:8888/druid/indexer/v1/supervisor
```

## Security Configuration

The `config/security` directory contains configuration for Druid's basic security. This is important for integrating with Apache Superset.

To enable security:

1. Add the following to `conf/druid/single-server/micro-quickstart/_common/common.runtime.properties`:

```properties
druid.extensions.loadList=["druid-kafka-indexing-service", "druid-datasketches", "druid-basic-security"]

# Security configuration
druid.auth.authenticatorChain=["MyBasicMetadataAuthenticator"]
druid.auth.authenticator.MyBasicMetadataAuthenticator.type=basic
druid.auth.authenticator.MyBasicMetadataAuthenticator.initialAdminPassword=admin
druid.auth.authenticator.MyBasicMetadataAuthenticator.initialInternalClientPassword=internal
druid.auth.authenticator.MyBasicMetadataAuthenticator.credentialsValidator.type=metadata
druid.auth.authenticator.MyBasicMetadataAuthenticator.skipOnFailure=false

druid.auth.authorizers=["MyBasicMetadataAuthorizer"]
druid.auth.authorizer.MyBasicMetadataAuthorizer.type=basic
```

2. Restart Druid

## Querying Data

Once data is flowing into Druid, you can query it using the Druid SQL interface or via the REST API.

### Druid SQL Console

Access the Druid SQL Console at: http://localhost:8888/unified-console.html#sql

### Example Queries

```sql
-- Get average price by city
SELECT city, AVG(price) as avg_price
FROM "real_estate_transaction_kstreams"
GROUP BY city
ORDER BY avg_price DESC
LIMIT 10

-- Get count of transactions by property type
SELECT type, COUNT(*) as transaction_count
FROM "real_estate_transaction_kstreams"
GROUP BY type
ORDER BY transaction_count DESC

-- Get average price per square foot by house type
SELECT house_type, AVG(price_per_sqft) as avg_price_per_sqft
FROM "real_estate_transaction_kstreams"
GROUP BY house_type
ORDER BY avg_price_per_sqft DESC
```

## Integration with Superset

Apache Druid can be integrated with Apache Superset for visualization and dashboarding. See the Superset integration documentation for details.

## Monitoring

Druid provides several monitoring endpoints:

- **Console**: http://localhost:8888
- **Overlord**: http://localhost:8081
- **Coordinator**: http://localhost:8081
- **Broker**: http://localhost:8082
- **Historical**: http://localhost:8083
- **MiddleManager**: http://localhost:8091
- **Router**: http://localhost:8888