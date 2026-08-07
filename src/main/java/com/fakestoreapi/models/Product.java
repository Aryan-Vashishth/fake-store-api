package com.fakestoreapi.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a product as returned by the {@code /products} endpoints.
 *
 * <p>{@code @JsonIgnoreProperties(ignoreUnknown = true)} is applied so that additional
 * fields returned by the API (e.g. {@code rating}) do not cause deserialisation failures.
 * Only the fields relevant to the current test suite are mapped here.
 *
 * <p>The no-arg constructor is required by Jackson for deserialisation.
 * The convenience constructor omits {@code id} because FakeStoreAPI generates the ID
 * server-side; it is only populated on GET responses, not on POST request bodies.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {

    private Integer id;
    private String title;
    private Double price;
    private String description;
    private String category;
    private String image;

    public Product() {
    }

    public Product(String title, Double price, String description, String category, String image) {
        this.title = title;
        this.price = price;
        this.description = description;
        this.category = category;
        this.image = image;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", title='" + title + "', price=" + price
                + ", category='" + category + "'}";
    }
}
