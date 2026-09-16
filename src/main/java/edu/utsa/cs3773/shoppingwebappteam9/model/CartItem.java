package edu.utsa.cs3773.shoppingwebappteam9.model;

/**
 * Week 2 mock model for a cart line item.
 *
 * This is a plain POJO, not a JPA @Entity. In Sprint 1 (Weeks 3-4) this either
 * becomes the real entity or gets replaced by a DTO backed by the real
 * items/orders tables once the schema from Week 1 is wired in. Field names
 * here (id, name, imageFile, unitPrice, salePrice, quantity) are the mock
 * data shape — keep them stable, since Max (R2) and Amir (R4) will be
 * producing/consuming matching shapes for items and sale items.
 */
public class CartItem {

    private Long id;
    private String name;
    private String imageFile;
    private double unitPrice;
    private Double salePrice; // null when the item is not on sale
    private int quantity;

    public CartItem() {
    }

    public CartItem(Long id, String name, String imageFile, double unitPrice, Double salePrice, int quantity) {
        this.id = id;
        this.name = name;
        this.imageFile = imageFile;
        this.unitPrice = unitPrice;
        this.salePrice = salePrice;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageFile() {
        return imageFile;
    }

    public void setImageFile(String imageFile) {
        this.imageFile = imageFile;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(Double salePrice) {
        this.salePrice = salePrice;
    }

    public boolean isOnSale() {
        return salePrice != null;
    }

    public double getEffectivePrice() {
        return isOnSale() ? salePrice : unitPrice;
    }

    public double getLineTotal() {
        return getEffectivePrice() * quantity;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}