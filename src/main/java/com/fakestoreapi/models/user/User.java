package com.fakestoreapi.models.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a user as returned by the {@code /users} endpoints.
 *
 * <p>The FakeStoreAPI user object is deeply nested ({@link Name}, {@link Address},
 * {@link Geolocation}). Only top-level fields are mapped in this class; nested objects
 * delegate to their own model classes.
 *
 * <p>{@code @JsonIgnoreProperties(ignoreUnknown = true)} is applied so that any
 * undocumented fields the API includes do not break deserialisation.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private Integer id;
    private String email;
    private String username;
    private String password;
    private Name name;
    private Address address;
    private String phone;

    public User() {
    }

    public User(String email, String username, String password, Name name, Address address, String phone) {
        this.email = email;
        this.username = username;
        this.password = password;
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Name getName() {
        return name;
    }

    public void setName(Name name) {
        this.name = name;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
