package com.fakestoreapi.models.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Geolocation {

    private String lat;
    private String lon; // note: API uses "long" but it's a reserved word in Java

    public Geolocation() {
    }

    public Geolocation(String lat, String lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    // Jackson maps JSON "long" -> this property via @JsonProperty
    @com.fasterxml.jackson.annotation.JsonProperty("long")
    public String getLon() {
        return lon;
    }

    @com.fasterxml.jackson.annotation.JsonProperty("long")
    public void setLon(String lon) {
        this.lon = lon;
    }
}
