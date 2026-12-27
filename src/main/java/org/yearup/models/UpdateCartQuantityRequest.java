package org.yearup.models;

public class UpdateCartQuantityRequest {
    // Store the quantity requested by the customer.
    private Integer quantity;

    // Default constructor used when converting JSON into Java.
    public UpdateCartQuantityRequest() {
    }

    // Retrieve the requested quantity.
    public Integer getQuantity() {
        return quantity;
    }

    // Set the requested quantity.
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}