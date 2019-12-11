#!/bin/bash

# Setup script for Apache Superset in the Real-Time Real Estate Analytics Platform

# Exit on error
set -e

# Default values
SUPERSET_DIR="$HOME/superset"
CONFIG_DIR="../dashboards"
CHARTS_DIR="../charts"
SUPERSET_HOST="localhost"
SUPERSET_PORT=8088
PINOT_HOST="localhost"
PINOT_CONTROLLER_PORT=9000
PINOT_BROKER_PORT=8099
DRUID_HOST="localhost"
DRUID_PORT=8888

# Parse command line arguments
while [[ $# -gt 0 ]]; do
  key="$1"
  case $key in
    --superset-dir)
      SUPERSET_DIR="$2"
      shift
      shift
      ;;
    --config-dir)
      CONFIG_DIR="$2"
      shift
      shift
      ;;
    --charts-dir)
      CHARTS_DIR="$2"
      shift
      shift
      ;;
    --superset-host)
      SUPERSET_HOST="$2"
      shift
      shift
      ;;
    --superset-port)
      SUPERSET_PORT="$2"
      shift
      shift
      ;;
    --pinot-host)
      PINOT_HOST="$2"
      shift
      shift
      ;;
    --pinot-controller-port)
      PINOT_CONTROLLER_PORT="$2"
      shift
      shift
      ;;
    --pinot-broker-port)
      PINOT_BROKER_PORT="$2"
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
      echo "  --superset-dir DIR        Path to Superset installation directory (default: $SUPERSET_DIR)"
      echo "  --config-dir DIR          Path to dashboard configuration directory (default: $CONFIG_DIR)"
      echo "  --charts-dir DIR          Path to charts configuration directory (default: $CHARTS_DIR)"
      echo "  --superset-host HOST      Superset host (default: $SUPERSET_HOST)"
      echo "  --superset-port PORT      Superset port (default: $SUPERSET_PORT)"
      echo "  --pinot-host HOST         Pinot host (default: $PINOT_HOST)"
      echo "  --pinot-controller-port PORT  Pinot controller port (default: $PINOT_CONTROLLER_PORT)"
      echo "  --pinot-broker-port PORT  Pinot broker port (default: $PINOT_BROKER_PORT)"
      echo "  --druid-host HOST         Druid host (default: $DRUID_HOST)"
      echo "  --druid-port PORT         Druid port (default: $DRUID_PORT)"
      echo "  --help                    Show this help message"
      exit 0
      ;;
    *)
      echo "Unknown option: $1"
      exit 1
      ;;
  esac
done

echo "Setting up Apache Superset for Real Estate Analytics..."

# Check if Python is installed
if ! command -v python3 &> /dev/null; then
  echo "Error: Python 3 is required but not installed."
  exit 1
fi

# Create Superset directory if it doesn't exist
if [ ! -d "$SUPERSET_DIR" ]; then
  echo "Creating Superset directory: $SUPERSET_DIR"
  mkdir -p "$SUPERSET_DIR"
fi

# Create Python virtual environment
if [ ! -d "$SUPERSET_DIR/venv" ]; then
  echo "Creating Python virtual environment..."
  cd "$SUPERSET_DIR"
  python3 -m venv venv
  source venv/bin/activate
  
  # Install Superset
  echo "Installing Apache Superset..."
  pip install apache-superset
  
  # Install database drivers
  pip install sqlalchemy-trino
  pip install sqlalchemy-druid
  
  # Initialize Superset
  echo "Initializing Superset..."
  superset db upgrade
  
  # Create admin user
  echo "Creating admin user..."
  superset fab create-admin \
      --username admin \
      --firstname Superset \
      --lastname Admin \
      --email admin@superset.com \
      --password admin
  
  # Initialize roles and permissions
  superset init
else
  echo "Using existing Superset installation at $SUPERSET_DIR"
  cd "$SUPERSET_DIR"
  source venv/bin/activate
fi

# Check if Superset is running
echo "Checking if Superset is running..."
if ! curl -s "http://$SUPERSET_HOST:$SUPERSET_PORT/health" > /dev/null; then
  echo "Starting Superset..."
  nohup superset run -p $SUPERSET_PORT --with-threads --reload > /tmp/superset.log 2>&1 &
  
  # Wait for Superset to start
  echo "Waiting for Superset to start (this may take a few minutes)..."
  for i in {1..60}; do
    if curl -s "http://$SUPERSET_HOST:$SUPERSET_PORT/health" > /dev/null; then
      echo "Superset started successfully."
      break
    fi
    if [ $i -eq 60 ]; then
      echo "Error: Superset failed to start within the timeout period."
      echo "Check the logs at /tmp/superset.log for details."
      exit 1
    fi
    sleep 5
  done
else
  echo "Superset is already running."
fi

# Add Pinot database connection
echo "Adding Pinot database connection..."
superset set-database-uri \
  --database-name "Pinot Real Estate Analytics" \
  --uri "pinot+http://$PINOT_HOST:$PINOT_BROKER_PORT/query?controller=http://$PINOT_HOST:$PINOT_CONTROLLER_PORT/"

# Add Druid database connection
echo "Adding Druid database connection..."
superset set-database-uri \
  --database-name "Druid Real Estate Analytics" \
  --uri "druid://$DRUID_HOST:$DRUID_PORT/druid/v2/sql"

# Import datasets
echo "Importing datasets..."

# Import Pinot dataset
PINOT_DATASET_ID=$(superset import-dataset \
  --database-name "Pinot Real Estate Analytics" \
  --table-name "real_estate_transaction_kstreams" \
  --schema "" \
  | grep -oP 'id: \K\d+')

echo "Imported Pinot dataset with ID: $PINOT_DATASET_ID"

# Import Druid dataset
DRUID_DATASET_ID=$(superset import-dataset \
  --database-name "Druid Real Estate Analytics" \
  --table-name "real_estate_transaction_kstreams" \
  --schema "" \
  | grep -oP 'id: \K\d+')

echo "Imported Druid dataset with ID: $DRUID_DATASET_ID"

# Import charts
echo "Importing charts..."
for chart_file in "$CHARTS_DIR"/*.json; do
  if [ -f "$chart_file" ]; then
    chart_name=$(basename "$chart_file" .json)
    echo "Importing chart: $chart_name"
    
    # Update dataset ID in chart configuration
    sed -i "s/\"datasource\": \"real_estate_transaction_kstreams\"/\"datasource\": \"$PINOT_DATASET_ID\"/g" "$chart_file"
    sed -i "s/\"id\": 1/\"id\": $PINOT_DATASET_ID/g" "$chart_file"
    
    # Import chart
    CHART_ID=$(superset import-chart \
      --path "$chart_file" \
      | grep -oP 'id: \K\d+')
    
    echo "Imported chart $chart_name with ID: $CHART_ID"
  fi
done

# Import dashboards
echo "Importing dashboards..."
for dashboard_file in "$CONFIG_DIR"/*.json; do
  if [ -f "$dashboard_file" ]; then
    dashboard_name=$(basename "$dashboard_file" .json)
    echo "Importing dashboard: $dashboard_name"
    
    # Import dashboard
    DASHBOARD_ID=$(superset import-dashboard \
      --path "$dashboard_file" \
      | grep -oP 'id: \K\d+')
    
    echo "Imported dashboard $dashboard_name with ID: $DASHBOARD_ID"
  fi
done

echo "\nSetup complete. Superset is now configured for real estate analytics."
echo "You can access the Superset UI at: http://$SUPERSET_HOST:$SUPERSET_PORT"
echo "Username: admin"
echo "Password: admin"