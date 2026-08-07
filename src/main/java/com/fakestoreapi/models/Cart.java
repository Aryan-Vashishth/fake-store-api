package com.fakestoreapi.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Represents a shopping cart as returned by the {@code /carts} endpoints.
 *
 * <p>{@code @JsonIgnoreProperties(ignoreUnknown = true)} is applied so that if FakeStoreAPI
 * adds new fields in a future release (e.g. {@code __v} in some responses), Jackson will
 * silently skip them instead of throwing an {@code UnrecognizedPropertyException}.
 * This keeps deserialization tolerant without requiring a schema change.
 *
 * <p>The no-arg constructor is required by Jackson for deserialisation.
 * The convenience constructor is used in tests when building request bodies.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cart {

    private Integer id;
    private Integer userId;
    private String date;
    private List<CartProduct> products;

    public Cart() {
    }

    public Cart(Integer userId, String date, List<CartProduct> products) {
        this.userId = userId;
        this.date = date;
        this.products = products;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<CartProduct> getProducts() {
        return products;
    }

    public void setProducts(List<CartProduct> products) {
        this.products = products;
    }
}
