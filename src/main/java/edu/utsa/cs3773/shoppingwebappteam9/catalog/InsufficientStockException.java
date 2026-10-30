package edu.utsa.cs3773.shoppingwebappteam9.catalog;

/** Raised when another feature requests more units than the catalog can supply. */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(Item item, int requestedQuantity) {
        super("Requested " + requestedQuantity + " of " + item.getName()
                + ", but only " + item.getAvailableQuantity() + " available.");
    }
}
