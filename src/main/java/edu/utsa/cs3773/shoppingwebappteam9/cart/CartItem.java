package edu.utsa.cs3773.shoppingwebappteam9.cart;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;

import java.math.BigDecimal;

/**
 * Read-only view of one cart line, built fresh from a real {@link Item} every
 * time the cart is rendered. It is never stored in the session (the session
 * only holds item id -> quantity), so names and prices can't go stale.
 *
 * Property names (id, name, imageFile, unitPrice, salePrice, onSale,
 * effectivePrice, quantity, lineTotal) match the old mock so cart.html keeps
 * working; unitPrice is now the regular price and money is BigDecimal.
 */
public class CartItem {

    private final Long id;
    private final String name;
    private final String imageFile;
    private final BigDecimal unitPrice;
    private final BigDecimal effectivePrice;
    private final boolean onSale;
    private final int quantity;
    private final int availableQuantity;

    private CartItem(Long id, String name, String imageFile, BigDecimal unitPrice,
                     BigDecimal effectivePrice, boolean onSale, int quantity, int availableQuantity) {
        this.id = id;
        this.name = name;
        this.imageFile = imageFile;
        this.unitPrice = unitPrice;
        this.effectivePrice = effectivePrice;
        this.onSale = onSale;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
    }

    /** The only place that reads Item getters - adjust here if Item's API differs. */
    public static CartItem from(Item item, int quantity) {
        return new CartItem(
                item.getId(),
                item.getName(),
                item.getImageFile(),
                item.getPrice(),
                item.getEffectivePrice(),
                item.isOnSale(),
                quantity,
                item.getAvailableQuantity());
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public String getImageFile() { return imageFile; }

    /** Regular (non-sale) price. */
    public BigDecimal getUnitPrice() { return unitPrice; }

    /** Sale price, or null when the item is not on sale. */
    public BigDecimal getSalePrice() { return onSale ? effectivePrice : null; }

    public boolean isOnSale() { return onSale; }

    public BigDecimal getEffectivePrice() { return effectivePrice; }

    public int getQuantity() { return quantity; }

    public int getAvailableQuantity() { return availableQuantity; }

    /** True if stock dropped below what's in the cart (admin edited the item). */
    public boolean isOverStock() { return quantity > availableQuantity; }

    public BigDecimal getLineTotal() {
        return effectivePrice.multiply(BigDecimal.valueOf(quantity));
    }
}