package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;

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

    // Deleted through My Listings but kept because past orders still point at it.
    // Archived items are always inactive, so shoppers never see them either.
    @ColumnDefault("false")
    @Column(nullable = false)
    private boolean archived;

    // Photos uploaded through My Listings, main one first. imageFile always mirrors the
    // first (or the placeholder), so pages that only show one image need no changes.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "item_photos", joinColumns = @JoinColumn(name = "item_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "image_file", length = 255, nullable = false)
    private List<String> photos = new ArrayList<>();

    // Custom fields the admin added in My Listings ("Color: Red, Blue"), shown on the product page.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "item_fields", joinColumns = @JoinColumn(name = "item_id"))
    @OrderColumn(name = "sort_order")
    private List<ItemField> fields = new ArrayList<>();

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
    public boolean isArchived() { return archived; }
    /** Archiving also deactivates, so an archived item can't be bought. */
    public void archive() {
        this.archived = true;
        this.active = false;
    }

    /** Uploaded photos, or just imageFile for items that have none (the seeded placeholders). */
    public List<String> getGallery() {
        return photos.isEmpty() ? List.of(imageFile) : List.copyOf(photos);
    }
    public List<String> getPhotos() { return photos; }
    /** Replaces the photos and points imageFile at the new main one. */
    public void setPhotos(List<String> photos, String fallbackImageFile) {
        this.photos.clear();
        this.photos.addAll(photos);
        this.imageFile = photos.isEmpty() ? fallbackImageFile : photos.get(0);
    }
    public List<ItemField> getFields() { return fields; }
    /** Fields with more than one value: the shopper picks one of each before adding to the cart. */
    public List<ItemField> getChoiceFields() {
        return fields.stream().filter(f -> f.getValues().size() > 1).toList();
    }
    public boolean hasChoices() { return !getChoiceFields().isEmpty(); }
    public void setFields(List<ItemField> fields) {
        this.fields.clear();
        this.fields.addAll(fields);
    }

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
