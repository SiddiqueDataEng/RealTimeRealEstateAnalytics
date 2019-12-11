package com.realestate.sparkstreaming

import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.streaming.Trigger
import org.apache.spark.sql.types._

/**
 * Spark Streaming application that aggregates real estate transaction data by city and property type.
 */
object SparkAggregateDemo {

  def main(args: Array[String]): Unit = {
    // Create Spark session
    val spark = SparkSession.builder()
      .appName("RealEstateAggregateDemo")
      .master("local[*]")
      .getOrCreate()

    import spark.implicits._
    
    // Set log level
    spark.sparkContext.setLogLevel("WARN")

    // Define the schema for the input data
    val schema = RealEstateInputSchema.schema

    // Read from Kafka source
    val kafkaSource = spark.readStream
      .format("kafka")
      .option("kafka.bootstrap.servers", "localhost:9092")
      .option("subscribe", "real_estate_transactions_source")
      .option("startingOffsets", "latest")
      .load()

    // Parse JSON data
    val jsonData = kafkaSource.selectExpr("CAST(value AS STRING) as json")
      .select(from_json($"json", schema).as("data"))
      .select("data.*")

    // Prepare data for aggregation
    val preparedData = jsonData
      // Convert city to lowercase for consistent grouping
      .withColumn("city", lower($"city"))
      // Ensure type is not null for grouping
      .withColumn("type", when($"type".isNull, "unknown").otherwise($"type"))

    // Aggregate data by city and type
    val aggregatedData = preparedData
      .groupBy($"city", $"type")
      .agg(
        count("*").as("count"),
        max($"source_time").as("source_time")
      )

    // Create a combined key for Kafka
    val outputData = aggregatedData
      .withColumn("key", concat($"city", lit("-"), $"type"))
      .toJSON
      .as[String]
      .selectExpr(
        "CAST(key AS STRING) as key",
        "CAST(value AS STRING) as value"
      )

    // Write to Kafka sink
    val query = outputData.writeStream
      .format("kafka")
      .option("kafka.bootstrap.servers", "localhost:9092")
      .option("topic", "real_estate_aggregate_spark")
      .option("checkpointLocation", "/tmp/spark-checkpoint/aggregate")
      .trigger(Trigger.ProcessingTime("5 seconds"))
      .start()

    // Wait for the query to terminate
    query.awaitTermination()
  }
}