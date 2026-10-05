package edu.utsa.cs3773.shoppingwebappteam9.order;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;

/**
 * Thrown by {@code placeOrder} when a line asks for more than is available.
 * Nothing has been written when this is thrown — the cart is untouched, and
 * checkout can name the item that ran out using {@link #getItemName()}.
 *
 * <p>An item an admin has deactivated counts as zero available.
 */
public class InsufficientStockException extends RuntimeException {

    private final long itemId;
    private final String itemName;
    private final int requested;
    private final int available;

    public InsufficientStockException(Item item, int requested, int available) {
        super("Only " + available + " of \"" + item.getName() + "\" available; " + requested + " requested.");
        this.itemId = item.getId();
        this.itemName = item.getName();
        this.requested = requested;
        this.available = available;
    }

    public long getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getRequested() { return requested; }
    public int getAvailable() { return available; }
}
