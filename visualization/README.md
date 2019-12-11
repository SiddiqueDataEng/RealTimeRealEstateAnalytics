# Visualization with Apache Superset

This directory contains configuration and setup instructions for visualizing real estate analytics data using Apache Superset.

## Overview

Apache Superset is an open-source data exploration and visualization platform that provides a rich set of visualizations and dashboarding capabilities. In this project, we use Superset to create interactive dashboards for real-time real estate analytics data stored in Apache Pinot and Apache Druid.

## Prerequisites

- Python 3.7+
- Docker (optional, for containerized deployment)
- Running instances of Apache Pinot and/or Apache Druid with real estate data

## Installation

### Option 1: Using Docker

```bash
# Pull the official Superset image
docker pull apache/superset

# Start Superset
docker run -d -p 8088:8088 --name superset apache/superset

# Create an admin user
docker exec -it superset superset fab create-admin \
    --username admin \
    --firstname Superset \
    --lastname Admin \
    --email admin@superset.com \
    --password admin

# Initialize the database
docker exec -it superset superset db upgrade

# Setup roles
docker exec -it superset superset init
```

### Option 2: Local Installation

```bash
# Create a virtual environment
python -m venv superset-env
source superset-env/bin/activate  # On Windows: superset-env\Scripts\activate

# Install Superset
pip install apache-superset

# Initialize Superset
superset db upgrade
superset fab create-admin
superset init

# Start Superset
superset run -p 8088 --with-threads --reload --debugger
```

## Connecting to Data Sources

### Connecting to Apache Pinot

1. Log in to Superset at http://localhost:8088
2. Go to **Data** > **Databases** > **+ Database**
3. Select **Apache Pinot** from the dropdown
4. Configure the connection:
   - **Display Name**: Pinot Real Estate Analytics
   - **SQLAlchemy URI**: `pinot+http://localhost:8099/query?controller=http://localhost:9000/`
5. Click **Test Connection** to verify
6. Click **Connect** to save

### Connecting to Apache Druid

1. Log in to Superset at http://localhost:8088
2. Go to **Data** > **Databases** > **+ Database**
3. Select **Apache Druid** from the dropdown
4. Configure the connection:
   - **Display Name**: Druid Real Estate Analytics
   - **SQLAlchemy URI**: `druid://localhost:8888/druid/v2/sql`
   - **Expose in SQL Lab**: Yes
5. Click **Test Connection** to verify
6. Click **Connect** to save

## Creating Datasets

After connecting to the data sources, you need to create datasets for visualization:

1. Go to **Data** > **Datasets** > **+ Dataset**
2. Select the database (Pinot or Druid)
3. Select the schema (default)
4. Select the table (e.g., `real_estate_transaction_kstreams`)
5. Click **Add** to create the dataset

## Example Dashboards

### Real Estate Market Overview Dashboard

This dashboard provides a high-level overview of the real estate market:

- **Charts**:
  - Average Price by City (Bar Chart)
  - Transaction Count by Property Type (Pie Chart)
  - Average Price per Square Foot by House Type (Bar Chart)
  - Price Distribution (Histogram)
  - Geographic Distribution of Properties (Map)

### Property Type Analysis Dashboard

This dashboard focuses on analyzing different property types:

- **Charts**:
  - Property Type Distribution by City (Heatmap)
  - Average Price Trend by Property Type (Line Chart)
  - Price Range by Property Type (Box Plot)
  - Top 10 Cities by Transaction Count (Bar Chart)

### Price Analysis Dashboard

This dashboard provides detailed price analysis:

- **Charts**:
  - Price vs. Square Footage (Scatter Plot)
  - Price per Square Foot by City (Bar Chart)
  - Price Distribution by Bedroom Count (Box Plot)
  - Price Trend Over Time (Line Chart)

## Creating Charts

To create a new chart:

1. Go to **Charts** > **+ Chart**
2. Select the dataset
3. Choose a visualization type
4. Configure the chart settings:
   - **Time**: Select the time column (e.g., `source_time`)
   - **Metrics**: Select the metrics to visualize (e.g., `AVG(price)`)
   - **Dimensions**: Select dimensions for grouping (e.g., `city`, `type`)
5. Click **Update Chart** to preview
6. Click **Save** to save the chart

## Creating Dashboards

To create a new dashboard:

1. Go to **Dashboards** > **+ Dashboard**
2. Enter a name for the dashboard
3. Click **Save**
4. Click **Edit Dashboard**
5. Add charts to the dashboard by clicking **+ Chart**
6. Arrange and resize charts as needed
7. Click **Save** to save the dashboard

## Example SQL Queries

Here are some example SQL queries you can run in Superset's SQL Lab:

```sql
-- Average price by city
SELECT city, AVG(price) as avg_price
FROM real_estate_transaction_kstreams
GROUP BY city
ORDER BY avg_price DESC
LIMIT 10;

-- Transaction count by property type
SELECT type, COUNT(*) as transaction_count
FROM real_estate_transaction_kstreams
GROUP BY type
ORDER BY transaction_count DESC;

-- Average price per square foot by house type
SELECT house_type, AVG(price_per_sqft) as avg_price_per_sqft
FROM real_estate_transaction_kstreams
GROUP BY house_type
ORDER BY avg_price_per_sqft DESC;

-- Price distribution by bedroom count
SELECT beds, 
       MIN(price) as min_price, 
       MAX(price) as max_price, 
       AVG(price) as avg_price, 
       COUNT(*) as count
FROM real_estate_transaction_kstreams
GROUP BY beds
ORDER BY beds;
```

## Scheduling and Alerts

Superset allows you to schedule reports and set up alerts:

1. **Scheduling Reports**:
   - Open a dashboard
   - Click on the three dots in the top right
   - Select **Schedule email report**
   - Configure the schedule and recipients

2. **Setting up Alerts**:
   - Open a chart
   - Click on the three dots in the top right
   - Select **Manage alerts**
   - Configure alert conditions and notifications

## Security

Superset provides role-based access control (RBAC) to secure your dashboards and data:

1. Go to **Settings** > **Security** > **List Roles**
2. Create or modify roles as needed
3. Assign permissions to roles
4. Assign users to roles

## Troubleshooting

### Common Issues with Pinot Connection

- **Connection Error**: Ensure that Pinot Controller and Broker are running
- **Table Not Found**: Verify that the table exists in Pinot and is properly configured
- **Query Error**: Check that the query syntax is compatible with Pinot SQL

### Common Issues with Druid Connection

- **Connection Error**: Ensure that Druid Router/Broker is running
- **Authentication Error**: Verify the credentials if authentication is enabled
- **Query Error**: Check that the query syntax is compatible with Druid SQL