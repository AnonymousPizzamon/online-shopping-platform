package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Persistent product shared by the catalog, cart, and admin features.
 * Prices use {@link BigDecimal} so checkout calculations remain exact.
 */
@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 120)
    private String name;

    @NotBlank
    @Size(max = 1000)
    private String description;

    @NotNull
    @DecimalMin("0.00")
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal price;

    @DecimalMin("0.00")
    @Column(precision = 12, scale = 2)
    private BigDecimal salePrice;

    @Min(0)
    private int availableQuantity;

    @NotBlank
    @Size(max = 255)
    private String imageFile;

    private boolean active = true;

    public Item() {
    }

    public Item(String name, String description, BigDecimal price, BigDecimal salePrice,
                int availableQuantity, String imageFile) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.salePrice = salePrice;
        this.availableQuantity = availableQuantity;
        this.imageFile = imageFile;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
    public String getImageFile() { return imageFile; }
    public void setImageFile(String imageFile) { this.imageFile = imageFile; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isAvailable() {
        return active && availableQuantity > 0;
    }

    /** A sale is valid only when it actually lowers the regular price. */
    public boolean isOnSale() {
        return salePrice != null && salePrice.compareTo(price) < 0;
    }

    /**
     * The single price consumers should use for display and cart calculations.
     */
    public BigDecimal getEffectivePrice() {
        return isOnSale() ? salePrice : price;
    }
}
