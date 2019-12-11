import time
from time import sleep
import json
import os
import argparse
from kafka import KafkaProducer

def setup_kafka_producer(bootstrap_servers):
    """
    Set up and return a Kafka producer
    """
    return KafkaProducer(
        bootstrap_servers=bootstrap_servers,
        value_serializer=lambda x: json.dumps(x).encode('utf-8')
    )

def generate_data(producer, data_file, topic_name, delay_seconds):
    """
    Generate data from the provided file and send to Kafka topic
    """
    try:
        with open(data_file, 'r') as real_estate_file:
            lines = real_estate_file.readlines()
            print(f"Loaded {len(lines)} records from {data_file}")
            print(f"Sending data to topic: {topic_name}")
            print(f"Press Ctrl+C to stop the generator")
            
            record_count = 0
            while True:
                for line in lines:
                    data = json.loads(line)
                    data['sourceTime'] = round(time.time() * 1000)
                    producer.send(topic_name, value=data)
                    record_count += 1
                    if record_count % 10 == 0:
                        print(f"Sent {record_count} records")
                    sleep(delay_seconds)
    except KeyboardInterrupt:
        print("\nStopping data generator")
    except Exception as e:
        print(f"Error: {e}")

def main():
    parser = argparse.ArgumentParser(description='Real Estate Data Generator for Kafka')
    parser.add_argument('--bootstrap-servers', default='localhost:9092', help='Kafka bootstrap servers')
    parser.add_argument('--topic', default='real_estate_transactions_source', help='Kafka topic name')
    parser.add_argument('--data-file', required=True, help='Path to the real estate data file')
    parser.add_argument('--delay', type=float, default=2.0, help='Delay between records in seconds')
    
    args = parser.parse_args()
    
    if not os.path.exists(args.data_file):
        print(f"Error: Data file {args.data_file} does not exist")
        return
    
    producer = setup_kafka_producer(args.bootstrap_servers.split(','))
    generate_data(producer, args.data_file, args.topic, args.delay)

if __name__ == "__main__":
    main()