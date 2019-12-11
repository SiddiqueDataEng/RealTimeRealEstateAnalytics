package com.realestate.kafkastreams.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Model class representing a real estate transaction from the source Kafka topic.
 */
public class RealEstateTransaction {
    private String street;
    private String city;
    private String zip;
    private String state;
    private String beds;
    private String baths;
    private String sqft;
    private String type;
    private String saleDate;
    private String price;
    private String latitude;
    private String longitude;
    private String sourceTime;

    public RealEstateTransaction() {
    }

    @JsonProperty("street")
    public String getStreet() {
        return street;
    }

    @JsonProperty("street")
    public void setStreet(String street) {
        this.street = street;
    }

    @JsonProperty("city")
    public String getCity() {
        return city;
    }

    @JsonProperty("city")
    public void setCity(String city) {
        this.city = city;
    }

    @JsonProperty("zip")
    public String getZip() {
        return zip;
    }

    @JsonProperty("zip")
    public void setZip(String zip) {
        this.zip = zip;
    }

    @JsonProperty("state")
    public String getState() {
        return state;
    }

    @JsonProperty("state")
    public void setState(String state) {
        this.state = state;
    }

    @JsonProperty("beds")
    public String getBeds() {
        return beds;
    }

    @JsonProperty("beds")
    public void setBeds(String beds) {
        this.beds = beds;
    }

    @JsonProperty("baths")
    public String getBaths() {
        return baths;
    }

    @JsonProperty("baths")
    public void setBaths(String baths) {
        this.baths = baths;
    }

    @JsonProperty("sq__ft")
    public String getSqft() {
        return sqft;
    }

    @JsonProperty("sq__ft")
    public void setSqft(String sqft) {
        this.sqft = sqft;
    }

    @JsonProperty("type")
    public String getType() {
        return type;
    }

    @JsonProperty("type")
    public void setType(String type) {
        this.type = type;
    }

    @JsonProperty("sale_date")
    public String getSaleDate() {
        return saleDate;
    }

    @JsonProperty("sale_date")
    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    @JsonProperty("price")
    public String getPrice() {
        return price;
    }

    @JsonProperty("price")
    public void setPrice(String price) {
        this.price = price;
    }

    @JsonProperty("latitude")
    public String getLatitude() {
        return latitude;
    }

    @JsonProperty("latitude")
    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    @JsonProperty("longitude")
    public String getLongitude() {
        return longitude;
    }

    @JsonProperty("longitude")
    public void setLongitude(String longitude) {
        this.longitude = longitude;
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
        return "RealEstateTransaction{" +
                "street='" + street + '\'' +
                ", city='" + city + '\'' +
                ", zip='" + zip + '\'' +
                ", state='" + state + '\'' +
                ", beds='" + beds + '\'' +
                ", baths='" + baths + '\'' +
                ", sqft='" + sqft + '\'' +
                ", type='" + type + '\'' +
                ", saleDate='" + saleDate + '\'' +
                ", price='" + price + '\'' +
                ", latitude='" + latitude + '\'' +
                ", longitude='" + longitude + '\'' +
                ", sourceTime='" + sourceTime + '\'' +
                '}';
    }
}