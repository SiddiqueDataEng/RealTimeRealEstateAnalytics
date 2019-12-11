# Real Estate Data Generator

This component generates real estate transaction data and sends it to a Kafka topic. It reads data from a JSON file containing real estate transactions and continuously publishes records to Kafka with a timestamp added to each record.

## Prerequisites

- Python 3.6 or higher
- Kafka cluster running and accessible
- `kafka-python` package installed

## Installation

```bash
pip install kafka-python
```

## Usage

```bash
python realEstateDataGenerator.py --data-file <path_to_data_file> [options]
```

### Command Line Arguments

- `--data-file`: (Required) Path to the JSON file containing real estate transaction data
- `--bootstrap-servers`: Kafka bootstrap servers (default: 'localhost:9092')
- `--topic`: Kafka topic name (default: 'real_estate_transactions_source')
- `--delay`: Delay between records in seconds (default: 2.0)

### Example

```bash
python realEstateDataGenerator.py --data-file ./SacremantoRealEstateTransactions.json --delay 1.0
```

## Data Format

The input data file should contain JSON objects, one per line, with the following structure:

```json
{
  "street": "3526 HIGH ST",
  "city": "SACRAMENTO",
  "zip": 95838,
  "state": "CA",
  "beds": 2,
  "baths": 1,
  "sq__ft": 836,
  "type": "Residential",
  "sale_date": "Wed May 21 00:00:00 EDT 2008",
  "price": 59222,
  "latitude": 38.631913,
  "longitude": -121.434879
}
```

The generator adds a `sourceTime` field with the current timestamp in milliseconds to each record before sending it to Kafka.

## Stopping the Generator

Press `Ctrl+C` to stop the data generator.