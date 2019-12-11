import time
from time import sleep
import json
import os
import argparse

def generate_data(data_file, delay_seconds):
    """
    Generate data from the provided file and print to console
    """
    try:
        with open(data_file, 'r') as real_estate_file:
            lines = real_estate_file.readlines()
            print(f"Loaded {len(lines)} records from {data_file}")
            print(f"Mock mode: Data will be printed to console")
            print(f"Press Ctrl+C to stop the generator")
            
            record_count = 0
            while True:
                for line in lines:
                    data = json.loads(line)
                    data['sourceTime'] = round(time.time() * 1000)
                    print(f"Record {record_count}: {json.dumps(data)}")
                    record_count += 1
                    if record_count % 10 == 0:
                        print(f"Processed {record_count} records")
                    sleep(delay_seconds)
    except KeyboardInterrupt:
        print("\nStopping data generator")
    except Exception as e:
        print(f"Error: {e}")

def main():
    parser = argparse.ArgumentParser(description='Mock Real Estate Data Generator')
    parser.add_argument('--data-file', required=True, help='Path to the real estate data file')
    parser.add_argument('--delay', type=float, default=2.0, help='Delay between records in seconds')
    
    args = parser.parse_args()
    
    if not os.path.exists(args.data_file):
        print(f"Error: Data file {args.data_file} does not exist")
        return
    
    generate_data(args.data_file, args.delay)

if __name__ == "__main__":
    main()