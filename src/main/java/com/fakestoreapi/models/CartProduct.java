package com.fakestoreapi.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a single line item inside a {@link Cart}.
 *
 * <p>FakeStoreAPI nests an array of these under the {@code products} field of every cart.
 * {@code @JsonIgnoreProperties(ignoreUnknown = true)} tolerates any extra fields the API
 * may return without breaking deserialisation.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartProduct {

    private Integer productId;
    private Integer quantity;

    public CartProduct() {
    }

    public CartProduct(Integer productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
