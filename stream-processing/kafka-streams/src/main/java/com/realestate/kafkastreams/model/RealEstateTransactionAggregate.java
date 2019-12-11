package com.realestate.kafkastreams.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Model class representing aggregated real estate transaction data by city and property type.
 */
public class RealEstateTransactionAggregate {
    private String city;
    private String type;
    private long count;
    private String sourceTime;

    public RealEstateTransactionAggregate() {
    }

    public RealEstateTransactionAggregate(String city, String type, long count, String sourceTime) {
        this.city = city;
        this.type = type;
        this.count = count;
        this.sourceTime = sourceTime;
    }

    /**
     * Creates a key for aggregation by combining city and type.
     * 
     * @param city The city name
     * @param type The property type
     * @return A combined key for aggregation
     */
    public static String aggregateKey(String city, String type) {
        return city + "-" + type;
    }

    @JsonProperty("city")
    public String getCity() {
        return city;
    }

    @JsonProperty("city")
    public void setCity(String city) {
        this.city = city;
    }

    @JsonProperty("type")
    public String getType() {
        return type;
    }

    @JsonProperty("type")
    public void setType(String type) {
        this.type = type;
    }

    @JsonProperty("count")
    public long getCount() {
        return count;
    }

    @JsonProperty("count")
    public void setCount(long count) {
        this.count = count;
    }

    @JsonProperty("source_time")
    public String getSourceTime() {
        return sourceTime;
    }

    @JsonProperty("source_time")
    public void setSourceTime(String sourceTime) {
        this.sourceTime = sourceTime;
    }

    @Override
    public String toString() {
        return "RealEstateTransactionAggregate{" +
                "city='" + city + '\'' +
                ", type='" + type + '\'' +
                ", count=" + count +
                ", sourceTime='" + sourceTime + '\'' +
                '}';
    }
}