#!/bin/bash

# Setup script for Apache Pinot in the Real-Time Real Estate Analytics Platform

# Exit on error
set -e

# Default values
PINOT_DIR="$HOME/apache-pinot-0.10.0-bin"
CONFIG_DIR="../config"
ZK_ADDRESS="localhost:2181"
CONTROLLER_PORT=9000
BROKER_PORT=8000
SERVER_PORT=8001

# Parse command line arguments
while [[ $# -gt 0 ]]; do
  key="$1"
  case $key in
    --pinot-dir)
      PINOT_DIR="$2"
      shift
      shift
      ;;
    --config-dir)
      CONFIG_DIR="$2"
      shift
      shift
      ;;
    --zk-address)
      ZK_ADDRESS="$2"
      shift
      shift
      ;;
    --controller-port)
      CONTROLLER_PORT="$2"
      shift
      shift
      ;;
    --broker-port)
      BROKER_PORT="$2"
      shift
      shift
      ;;
    --server-port)
      SERVER_PORT="$2"
      shift
      shift
      ;;
    --help)
      echo "Usage: $0 [options]"
      echo "Options:"
      echo "  --pinot-dir DIR        Path to Pinot installation directory (default: $PINOT_DIR)"
      echo "  --config-dir DIR       Path to configuration directory (default: $CONFIG_DIR)"
      echo "  --zk-address ADDR      ZooKeeper address (default: $ZK_ADDRESS)"
      echo "  --controller-port PORT Controller port (default: $CONTROLLER_PORT)"
      echo "  --broker-port PORT     Broker port (default: $BROKER_PORT)"
      echo "  --server-port PORT     Server port (default: $SERVER_PORT)"
      echo "  --help                 Show this help message"
      exit 0
      ;;
    *)
      echo "Unknown option: $1"
      exit 1
      ;;
  esac
done

echo "Starting Pinot components..."

# Check if Pinot directory exists
if [ ! -d "$PINOT_DIR" ]; then
  echo "Error: Pinot directory $PINOT_DIR does not exist."
  echo "Please download and extract Apache Pinot or specify the correct directory using --pinot-dir."
  exit 1
fi

# Check if ZooKeeper is running
echo "Checking if ZooKeeper is running..."
if ! nc -z $(echo $ZK_ADDRESS | cut -d: -f1) $(echo $ZK_ADDRESS | cut -d: -f2) > /dev/null 2>&1; then
  echo "Starting ZooKeeper..."
  $PINOT_DIR/bin/pinot-admin.sh StartZookeeper -zkPort $(echo $ZK_ADDRESS | cut -d: -f2)
  sleep 5
else
  echo "ZooKeeper is already running."
fi

# Start Pinot Controller
echo "Starting Pinot Controller..."
$PINOT_DIR/bin/pinot-admin.sh StartController \
  -zkAddress $ZK_ADDRESS \
  -controllerPort $CONTROLLER_PORT \
  -dataDir $PINOT_DIR/data/controller \
  -clusterName "RealEstateAnalytics"

sleep 5

# Start Pinot Broker
echo "Starting Pinot Broker..."
$PINOT_DIR/bin/pinot-admin.sh StartBroker \
  -zkAddress $ZK_ADDRESS \
  -brokerPort $BROKER_PORT

sleep 5

# Start Pinot Server
echo "Starting Pinot Server..."
$PINOT_DIR/bin/pinot-admin.sh StartServer \
  -zkAddress $ZK_ADDRESS \
  -serverPort $SERVER_PORT \
  -dataDir $PINOT_DIR/data/server

sleep 5

echo "All Pinot components started successfully."

# Add schemas and tables
echo "Adding schemas and tables..."

# Add Kafka Streams schema and table
echo "Adding Kafka Streams schema and table..."
$PINOT_DIR/bin/pinot-admin.sh AddSchema \
  -schemaFile $CONFIG_DIR/schema/real_estate_transaction_kstreams_schema.json \
  -exec

$PINOT_DIR/bin/pinot-admin.sh AddTable \
  -tableConfigFile $CONFIG_DIR/table/real_estate_transaction_kstreams_table.json \
  -exec

# Check if Flink schema and table exist and add them
if [ -f "$CONFIG_DIR/schema/real_estate_transaction_flink_schema.json" ] && \
   [ -f "$CONFIG_DIR/table/real_estate_transaction_flink_table.json" ]; then
  echo "Adding Flink schema and table..."
  $PINOT_DIR/bin/pinot-admin.sh AddSchema \
    -schemaFile $CONFIG_DIR/schema/real_estate_transaction_flink_schema.json \
    -exec

  $PINOT_DIR/bin/pinot-admin.sh AddTable \
    -tableConfigFile $CONFIG_DIR/table/real_estate_transaction_flink_table.json \
    -exec
fi

# Check if Spark schema and table exist and add them
if [ -f "$CONFIG_DIR/schema/real_estate_transaction_spark_schema.json" ] && \
   [ -f "$CONFIG_DIR/table/real_estate_transaction_spark_table.json" ]; then
  echo "Adding Spark schema and table..."
  $PINOT_DIR/bin/pinot-admin.sh AddSchema \
    -schemaFile $CONFIG_DIR/schema/real_estate_transaction_spark_schema.json \
    -exec

  $PINOT_DIR/bin/pinot-admin.sh AddTable \
    -tableConfigFile $CONFIG_DIR/table/real_estate_transaction_spark_table.json \
    -exec
fi

echo "Setup complete. Pinot is now running with the real estate transaction tables."
echo "You can access the Pinot Query Console at: http://localhost:$CONTROLLER_PORT"