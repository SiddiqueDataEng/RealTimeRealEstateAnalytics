package com.realestate.sparkstreaming

import org.apache.spark.sql.types._

/**
 * Defines the schema for real estate transaction input data.
 */
object RealEstateInputSchema {
  
  /**
   * Schema for the real estate transaction JSON data from Kafka.
   */
  val schema = StructType(Array(
    StructField("street", StringType),
    StructField("city", StringType),
    StructField("zip", StringType),
    StructField("state", StringType),
    StructField("beds", StringType),
    StructField("baths", StringType),
    StructField("sq__ft", StringType),
    StructField("type", StringType),
    StructField("sale_date", StringType),
    StructField("price", StringType),
    StructField("latitude", StringType),
    StructField("longitude", StringType),
    StructField("source_time", StringType)
  ))
}