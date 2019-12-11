# Real-Time Real Estate Analytics Platform Setup Script
# This script automates the setup and testing of the platform

# Configuration
$KAFKA_VERSION = "2.13-3.4.0"
$KAFKA_DIR = "F:\siddi\Big Data Realtime Streaming\kafka_$KAFKA_VERSION"
$PROJECT_DIR = "F:\siddi\Big Data Realtime Streaming\RealTimeRealEstateAnalytics"
$DATA_GENERATOR_DIR = "$PROJECT_DIR\data-generator"
$DATA_FILE = "SacremantoRealEstateTransactions.json"
$DATA_FILE_SOURCE = "F:\siddi\Big Data Realtime Streaming\02 Ingesting data into Kafka\008 SacremantoRealEstateTransactions.json"

# Function to create a Kafka topic using Start-Process to avoid command line length issues
function Create-KafkaTopic {
    param (
        [string]$TopicName,
        [int]$Partitions = 3,
        [int]$ReplicationFactor = 1
    )
    
    Write-Host "Creating Kafka topic: $TopicName" -ForegroundColor Cyan
    
    $topicBat = "$KAFKA_DIR\bin\windows\kafka-topics.bat"
    $arguments = "--create", "--topic", "$TopicName", "--bootstrap-server", "localhost:9092", "--partitions", "$Partitions", "--replication-factor", "$ReplicationFactor"
    
    $process = Start-Process -FilePath $topicBat -ArgumentList $arguments -NoNewWindow -Wait -PassThru
    
    if ($process.ExitCode -eq 0) {
        Write-Host "Topic $TopicName created successfully" -ForegroundColor Green
    } else {
        Write-Host "Failed to create topic $TopicName (Exit code: $($process.ExitCode))" -ForegroundColor Red
    }
}

# Function to list Kafka topics
function List-KafkaTopics {
    Write-Host "Listing Kafka topics:" -ForegroundColor Cyan
    
    $topicBat = "$KAFKA_DIR\bin\windows\kafka-topics.bat"
    $arguments = "--list", "--bootstrap-server", "localhost:9092"
    
    Start-Process -FilePath $topicBat -ArgumentList $arguments -NoNewWindow -Wait
}

# Check if Kafka directory exists
if (-not (Test-Path $KAFKA_DIR)) {
    Write-Host "Kafka directory not found at $KAFKA_DIR" -ForegroundColor Red
    Write-Host "Please make sure Kafka is downloaded and extracted to the correct location" -ForegroundColor Yellow
    exit 1
}

# Check if project directory exists
if (-not (Test-Path $PROJECT_DIR)) {
    Write-Host "Project directory not found at $PROJECT_DIR" -ForegroundColor Red
    exit 1
}

# Copy data file if it doesn't exist in the data-generator directory
if (-not (Test-Path "$DATA_GENERATOR_DIR\$DATA_FILE")) {
    Write-Host "Copying $DATA_FILE to data-generator directory" -ForegroundColor Cyan
    if (Test-Path $DATA_FILE_SOURCE) {
        Copy-Item -Path $DATA_FILE_SOURCE -Destination "$DATA_GENERATOR_DIR\$DATA_FILE" -Force
        Write-Host "Data file copied successfully" -ForegroundColor Green
    } else {
        Write-Host "Data file source not found at $DATA_FILE_SOURCE" -ForegroundColor Red
        Write-Host "Please make sure the data file exists at the correct location" -ForegroundColor Yellow
    }
}

# Start ZooKeeper
Write-Host "Starting ZooKeeper..." -ForegroundColor Cyan
$zookeeperProcess = Start-Process -FilePath "$KAFKA_DIR\bin\windows\zookeeper-server-start.bat" -ArgumentList "$KAFKA_DIR\config\zookeeper.properties" -NoNewWindow -PassThru

# Wait for ZooKeeper to start
Write-Host "Waiting for ZooKeeper to start (10 seconds)..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Start Kafka
Write-Host "Starting Kafka..." -ForegroundColor Cyan
$kafkaProcess = Start-Process -FilePath "$KAFKA_DIR\bin\windows\kafka-server-start.bat" -ArgumentList "$KAFKA_DIR\config\server.properties" -NoNewWindow -PassThru

# Wait for Kafka to start
Write-Host "Waiting for Kafka to start (15 seconds)..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

# Create Kafka topics
Write-Host "Creating Kafka topics..." -ForegroundColor Cyan
Create-KafkaTopic -TopicName "real_estate_transactions_source"
Create-KafkaTopic -TopicName "real_estate_transactions_transformed"
Create-KafkaTopic -TopicName "real_estate_transactions_aggregated"

# List topics to verify creation
List-KafkaTopics

# Run the mock data generator for testing
Write-Host "\nRunning mock data generator for testing..." -ForegroundColor Cyan
Write-Host "Press Ctrl+C to stop the generator after a few seconds" -ForegroundColor Yellow
Set-Location -Path $DATA_GENERATOR_DIR

try {
    # Run the mock data generator with a timeout
    $mockProcess = Start-Process -FilePath "python" -ArgumentList "mockDataGenerator.py", "--data-file", "$DATA_FILE", "--delay", "2.0" -NoNewWindow -PassThru
    
    # Let it run for 10 seconds then stop it
    Write-Host "Running mock generator for 10 seconds..." -ForegroundColor Yellow
    Start-Sleep -Seconds 10
    
    if (-not $mockProcess.HasExited) {
        Write-Host "Stopping mock data generator..." -ForegroundColor Cyan
        Stop-Process -Id $mockProcess.Id -Force
    }
} catch {
    Write-Host "Error running mock data generator: $_" -ForegroundColor Red
}

# Instructions for running the real data generator
Write-Host "\n\nTo run the real data generator with Kafka, use:" -ForegroundColor Green
Write-Host "python realEstateDataGenerator.py --data-file $DATA_FILE --bootstrap-servers localhost:9092 --topic real_estate_transactions_source --delay 2.0" -ForegroundColor White

# Instructions for stopping services
Write-Host "\nTo stop Kafka and ZooKeeper, press Ctrl+C in their respective terminal windows" -ForegroundColor Yellow
Write-Host "Or run the following commands to stop them:" -ForegroundColor Yellow
Write-Host "Stop-Process -Id $($kafkaProcess.Id) -Force # Stop Kafka" -ForegroundColor White
Write-Host "Stop-Process -Id $($zookeeperProcess.Id) -Force # Stop ZooKeeper" -ForegroundColor White

Write-Host "\nSetup and test completed!" -ForegroundColor Green