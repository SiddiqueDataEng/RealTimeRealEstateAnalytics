package com.realestate.sparkstreaming

import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.streaming.Trigger
import org.apache.spark.sql.types._

/**
 * Spark Streaming application that transforms real estate transaction data.
 * 
 * Transformations include:
 * - Converting city names to lowercase
 * - Converting state abbreviation "CA" to "California"
 * - Converting string values to appropriate numeric types
 * - Calculating price per square foot
 * - Categorizing properties by number of bedrooms
 */
object SparkTransformDemo {

  def main(args: Array[String]): Unit = {
    // Create Spark session
    val spark = SparkSession.builder()
      .appName("RealEstateTransformDemo")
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

    // Apply transformations
    val transformedData = jsonData
      // Convert city to lowercase
      .withColumn("city", lower($"city"))
      // Convert state CA to California
      .withColumn("state", when($"state" === "CA", "California").otherwise($"state"))
      // Convert string values to appropriate types
      .withColumn("beds", $"beds".cast(IntegerType))
      .withColumn("baths", $"baths".cast(DoubleType))
      .withColumn("sqft", $"sq__ft".cast(IntegerType))
      .withColumn("price", $"price".cast(IntegerType))
      .withColumn("latitude", $"latitude".cast(DoubleType))
      .withColumn("longitude", $"longitude".cast(DoubleType))
      // Calculate price per square foot
      .withColumn("price_per_sqft", when($"sqft" > 0, $"price" / $"sqft").otherwise(0.0))
      // Categorize house type based on number of beds
      .withColumn("house_type", 
        when($"beds" === 0, "STUDIO")
          .when($"beds" === 1, "ONE_BED")
          .when($"beds" === 2, "TWO_BED")
          .when($"beds" === 3, "THREE_BED")
          .when($"beds" >= 4, "FOUR_PLUS_BED")
          .otherwise("UNKNOWN")
      )
      // Select and rename fields for output
      .select(
        $"street",
        $"city",
        $"zip",
        $"state",
        $"beds",
        $"baths",
        $"sqft",
        $"type",
        $"sale_date",
        $"price",
        $"latitude",
        $"longitude",
        $"price_per_sqft",
        $"house_type",
        $"source_time"
      )

    // Convert back to JSON for Kafka output
    val outputData = transformedData.toJSON
      .as[String]
      .selectExpr("CAST(value AS STRING) as value")

    // Write to Kafka sink
    val query = outputData.writeStream
      .format("kafka")
      .option("kafka.bootstrap.servers", "localhost:9092")
      .option("topic", "real_estate_transformed_spark")
      .option("checkpointLocation", "/tmp/spark-checkpoint/transform")
      .trigger(Trigger.ProcessingTime("5 seconds"))
      .start()

    // Wait for the query to terminate
    query.awaitTermination()
  }
}