package com.realestate.kafkastreams.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Model class representing a transformed real estate transaction with additional derived fields.
 */
public class RealEstateTransactionTransformed {
    private String street;
    private String city;
    private String zip;
    private String state;
    private int beds;
    private double baths;
    private int sqft;
    private String type;
    private String saleDate;
    private int price;
    private double latitude;
    private double longitude;
    private double pricePerSqft;
    private HouseType houseType;
    private String sourceTime;

    public RealEstateTransactionTransformed() {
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
    public int getBeds() {
        return beds;
    }

    @JsonProperty("beds")
    public void setBeds(int beds) {
        this.beds = beds;
    }

    @JsonProperty("baths")
    public double getBaths() {
        return baths;
    }

    @JsonProperty("baths")
    public void setBaths(double baths) {
        this.baths = baths;
    }

    @JsonProperty("sqft")
    public int getSqft() {
        return sqft;
    }

    @JsonProperty("sqft")
    public void setSqft(int sqft) {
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
    public int getPrice() {
        return price;
    }

    @JsonProperty("price")
    public void setPrice(int price) {
        this.price = price;
    }

    @JsonProperty("latitude")
    public double getLatitude() {
        return latitude;
    }

    @JsonProperty("latitude")
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    @JsonProperty("longitude")
    public double getLongitude() {
        return longitude;
    }

    @JsonProperty("longitude")
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    @JsonProperty("price_per_sqft")
    public double getPricePerSqft() {
        return pricePerSqft;
    }

    @JsonProperty("price_per_sqft")
    public void setPricePerSqft(double pricePerSqft) {
        this.pricePerSqft = pricePerSqft;
    }

    @JsonProperty("house_type")
    public HouseType getHouseType() {
        return houseType;
    }

    @JsonProperty("house_type")
    public void setHouseType(HouseType houseType) {
        this.houseType = houseType;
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
        return "RealEstateTransactionTransformed{" +
                "street='" + street + '\'' +
                ", city='" + city + '\'' +
                ", zip='" + zip + '\'' +
                ", state='" + state + '\'' +
                ", beds=" + beds +
                ", baths=" + baths +
                ", sqft=" + sqft +
                ", type='" + type + '\'' +
                ", saleDate='" + saleDate + '\'' +
                ", price=" + price +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", pricePerSqft=" + pricePerSqft +
                ", houseType=" + houseType +
                ", sourceTime='" + sourceTime + '\'' +
                '}';
    }
}