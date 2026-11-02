package edu.utsa.cs3773.shoppingwebappteam9.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Where an {@link Order} ships, as typed on the checkout page. Stored in the
 * orders table itself; orders placed before addresses were recorded (and the
 * seeded demo orders) have none, so {@code Order.getShippingAddress()} can be null.
 */
@Embeddable
public class ShippingAddress {

    @Column(name = "ship_full_name", length = 100)
    private String fullName;

    @Column(name = "ship_street", length = 200)
    private String street;

    @Column(name = "ship_city", length = 100)
    private String city;

    @Column(name = "ship_state", length = 50)
    private String state;

    @Column(name = "ship_zip", length = 20)
    private String zip;

    protected ShippingAddress() {
    }

    public ShippingAddress(String fullName, String street, String city, String state, String zip) {
        this.fullName = trim(fullName);
        this.street = trim(street);
        this.city = trim(city);
        this.state = trim(state);
        this.zip = trim(zip);
    }

    /** Null when every field was filled in (and fits its column), otherwise a message for the checkout page. */
    public String problem() {
        if (fullName.isEmpty() || street.isEmpty() || city.isEmpty() || state.isEmpty() || zip.isEmpty()) {
            return "Please fill in every part of the shipping address.";
        }
        if (fullName.length() > 100 || street.length() > 200 || city.length() > 100
                || state.length() > 50 || zip.length() > 20) {
            return "Part of the shipping address is too long.";
        }
        return null;
    }

    public String getFullName() { return fullName; }
    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZip() { return zip; }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
