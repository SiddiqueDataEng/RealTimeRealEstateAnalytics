#!/bin/bash

# Setup script for Apache Druid in the Real-Time Real Estate Analytics Platform

# Exit on error
set -e

# Default values
DRUID_DIR="$HOME/apache-druid-0.23.0"
CONFIG_DIR="../config"
DRUID_HOST="localhost"
DRUID_PORT=8888

# Parse command line arguments
while [[ $# -gt 0 ]]; do
  key="$1"
  case $key in
    --druid-dir)
      DRUID_DIR="$2"
      shift
      shift
      ;;
    --config-dir)
      CONFIG_DIR="$2"
      shift
      shift
      ;;
    --druid-host)
      DRUID_HOST="$2"
      shift
      shift
      ;;
    --druid-port)
      DRUID_PORT="$2"
      shift
      shift
      ;;
    --help)
      echo "Usage: $0 [options]"
      echo "Options:"
      echo "  --druid-dir DIR        Path to Druid installation directory (default: $DRUID_DIR)"
      echo "  --config-dir DIR       Path to configuration directory (default: $CONFIG_DIR)"
      echo "  --druid-host HOST      Druid host (default: $DRUID_HOST)"
      echo "  --druid-port PORT      Druid port (default: $DRUID_PORT)"
      echo "  --help                 Show this help message"
      exit 0
      ;;
    *)
      echo "Unknown option: $1"
      exit 1
      ;;
  esac
done

echo "Setting up Apache Druid for Real Estate Analytics..."

# Check if Druid directory exists
if [ ! -d "$DRUID_DIR" ]; then
  echo "Error: Druid directory $DRUID_DIR does not exist."
  echo "Please download and extract Apache Druid or specify the correct directory using --druid-dir."
  exit 1
fi

# Check if Druid is running
echo "Checking if Druid is running..."
if ! curl -s "http://$DRUID_HOST:$DRUID_PORT/status" > /dev/null; then
  echo "Starting Druid..."
  cd "$DRUID_DIR"
  nohup bin/start-micro-quickstart > /tmp/druid-startup.log 2>&1 &
  
  # Wait for Druid to start
  echo "Waiting for Druid to start (this may take a few minutes)..."
  for i in {1..60}; do
    if curl -s "http://$DRUID_HOST:$DRUID_PORT/status" > /dev/null; then
      echo "Druid started successfully."
      break
    fi
    if [ $i -eq 60 ]; then
      echo "Error: Druid failed to start within the timeout period."
      echo "Check the logs at /tmp/druid-startup.log for details."
      exit 1
    fi
    sleep 5
  done
else
  echo "Druid is already running."
fi

# Configure Druid security
echo "Configuring Druid security..."
DRUID_COMMON_PROPERTIES="$DRUID_DIR/conf/druid/single-server/micro-quickstart/_common/common.runtime.properties"

# Backup the original properties file
cp "$DRUID_COMMON_PROPERTIES" "${DRUID_COMMON_PROPERTIES}.bak"

# Update the properties file to include basic security
if ! grep -q "druid-basic-security" "$DRUID_COMMON_PROPERTIES"; then
  # Update the extensions load list
  sed -i 's/druid\.extensions\.loadList=\[\(.*\)\]/druid.extensions.loadList=[\1, "druid-basic-security"]/' "$DRUID_COMMON_PROPERTIES"
  
  # Add security configuration
  cat "$CONFIG_DIR/security/druid-basic-security.json" | while read line; do
    echo "$line" >> "$DRUID_COMMON_PROPERTIES"
  done
  
  echo "Security configuration added to $DRUID_COMMON_PROPERTIES"
  echo "You will need to restart Druid for these changes to take effect."
else
  echo "Security configuration already exists in $DRUID_COMMON_PROPERTIES"
fi

# Submit Kafka ingestion supervisor
echo "Submitting Kafka ingestion supervisor..."
SUPERVISOR_FILE="$CONFIG_DIR/supervisor/real_estate_transaction_kstreams_supervisor.json"

if [ -f "$SUPERVISOR_FILE" ]; then
  curl -X POST -H "Content-Type: application/json" \
    -d @"$SUPERVISOR_FILE" \
    "http://$DRUID_HOST:$DRUID_PORT/druid/indexer/v1/supervisor"
  
  echo "\nKafka ingestion supervisor submitted successfully."
else
  echo "Error: Supervisor file $SUPERVISOR_FILE does not exist."
  exit 1
fi

# Check if Flink and Spark supervisor files exist and submit them
FLINK_SUPERVISOR_FILE="$CONFIG_DIR/supervisor/real_estate_transaction_flink_supervisor.json"
SPARK_SUPERVISOR_FILE="$CONFIG_DIR/supervisor/real_estate_transaction_spark_supervisor.json"

if [ -f "$FLINK_SUPERVISOR_FILE" ]; then
  echo "Submitting Flink ingestion supervisor..."
  curl -X POST -H "Content-Type: application/json" \
    -d @"$FLINK_SUPERVISOR_FILE" \
    "http://$DRUID_HOST:$DRUID_PORT/druid/indexer/v1/supervisor"
  
  echo "\nFlink ingestion supervisor submitted successfully."
fi

if [ -f "$SPARK_SUPERVISOR_FILE" ]; then
  echo "Submitting Spark ingestion supervisor..."
  curl -X POST -H "Content-Type: application/json" \
    -d @"$SPARK_SUPERVISOR_FILE" \
    "http://$DRUID_HOST:$DRUID_PORT/druid/indexer/v1/supervisor"
  
  echo "\nSpark ingestion supervisor submitted successfully."
fi

echo "\nSetup complete. Druid is now configured for real estate analytics."
echo "You can access the Druid Console at: http://$DRUID_HOST:$DRUID_PORT"