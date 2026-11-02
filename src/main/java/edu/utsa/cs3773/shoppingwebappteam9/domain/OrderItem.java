package edu.utsa.cs3773.shoppingwebappteam9.domain;

import java.math.BigDecimal;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One line of an {@link Order}. Create these through {@link Order#addItem}.
 *
 * <p>{@code unitPrice} is a snapshot of what the customer paid, not a lookup:
 * if an admin edits the item's price later (A2), past orders keep their totals.
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false)
    private int quantity;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    /** What the customer picked, e.g. "Color: Red · Size: M"; null when the item had no choices. */
    @Column(length = 500)
    private String options;

    protected OrderItem() {
    }

    OrderItem(Order order, Item item, int quantity, BigDecimal unitPrice, String options) {
        this.order = order;
        this.item = item;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.options = options == null || options.isBlank() ? null : options;
    }

    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public Item getItem() { return item; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getOptions() { return options; }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
