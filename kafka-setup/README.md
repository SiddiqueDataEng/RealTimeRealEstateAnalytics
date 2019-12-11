# Kafka Setup for Real-Time Real Estate Analytics

This guide provides instructions for setting up Apache Kafka for the Real-Time Real Estate Analytics platform.

## Prerequisites

- Java 8 or higher
- ZooKeeper (included with Kafka)

## Installation

1. Download Apache Kafka from the [official website](https://kafka.apache.org/downloads)
2. Extract the downloaded archive

```bash
tar -xzf kafka_2.13-3.4.0.tgz
cd kafka_2.13-3.4.0
```

## Starting Kafka

### Start ZooKeeper

```bash
# Start ZooKeeper (keep this terminal open)
bin/zookeeper-server-start.sh config/zookeeper.properties
```

### Start Kafka Broker

Open a new terminal and run:

```bash
# Start Kafka broker (keep this terminal open)
bin/kafka-server-start.sh config/server.properties
```

## Creating Topics

Create the necessary topics for the Real-Time Real Estate Analytics platform:

```bash
# Source topic for raw real estate transactions
bin/kafka-topics.sh --create --topic real_estate_transactions_source --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1

# Topics for transformed data from different processing engines
bin/kafka-topics.sh --create --topic real_estate_transformed_flink --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic real_estate_transformed_spark --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic real_estate_transformed_kstreams --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1

# Topics for aggregated data from different processing engines
bin/kafka-topics.sh --create --topic real_estate_aggregate_flink --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic real_estate_aggregate_spark --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic real_estate_aggregate_kstreams --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

## Verifying Topic Creation

List all topics to verify they were created successfully:

```bash
bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```

## Monitoring Topics

You can use the Kafka console consumer to monitor the data flowing through the topics:

```bash
# Monitor source data
bin/kafka-console-consumer.sh --topic real_estate_transactions_source --bootstrap-server localhost:9092

# Monitor transformed data (example for Flink)
bin/kafka-console-consumer.sh --topic real_estate_transformed_flink --bootstrap-server localhost:9092

# Monitor aggregated data (example for Flink)
bin/kafka-console-consumer.sh --topic real_estate_aggregate_flink --bootstrap-server localhost:9092
```

## Deleting Topics

If you need to delete and recreate topics:

```bash
bin/kafka-topics.sh --delete --topic real_estate_transactions_source --bootstrap-server localhost:9092
```

## Stopping Kafka

### Windows

To stop Kafka and ZooKeeper on Windows:

```powershell
# RECOMMENDED: Use PowerShell to stop the processes
# Stop Kafka broker
Stop-Process -Id <kafka-process-id> -Force

# Stop ZooKeeper
Stop-Process -Id <zookeeper-process-id> -Force

# ALTERNATIVE: Use the stop scripts (Note: May show 'wmic' errors on some Windows systems)
# Stop Kafka broker
& "<kafka-path>\bin\windows\kafka-server-stop.bat"

# Stop ZooKeeper
& "<kafka-path>\bin\windows\zookeeper-server-stop.bat"
```

> **Note for Windows Users**: The Kafka and ZooKeeper stop scripts may show `'wmic' is not recognized` errors on some Windows systems. This is because the scripts use the Windows Management Instrumentation Command-line (WMIC) utility, which might not be available on all Windows versions. In such cases, use the `Stop-Process` command or simply close the terminal window.

### Linux/Mac

To stop Kafka and ZooKeeper on Linux/Mac:

```bash
# Stop Kafka broker
bin/kafka-server-stop.sh

# Stop ZooKeeper
bin/zookeeper-server-stop.sh
```

## Troubleshooting

### Connection Issues

If you encounter connection issues, verify:

1. ZooKeeper is running and accessible on port 2181
2. Kafka broker is running and accessible on port 9092
3. No firewall is blocking the connections

### Topic Creation Failures

If topic creation fails:

1. Ensure ZooKeeper and Kafka are running
2. Check if the topic already exists
3. Verify you have write permissions to the Kafka logs directory

### Data Not Flowing

If data is not flowing through the topics:

1. Verify the producer is running and configured correctly
2. Check for errors in the producer logs
3. Ensure the topic exists and is properly configured