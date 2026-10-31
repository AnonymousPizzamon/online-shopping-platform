package edu.utsa.cs3773.shoppingwebappteam9.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * A placed order. Written only by {@code order.OrderService.placeOrder};
 * read by the confirmation page and by Figgy's admin order screens (A6, A7).
 *
 * <p>A7 sorts history by date, customer and dollar total, which is why
 * {@code placedAt}, {@code customer} and {@code total} are all stored. Pass
 * these property names to {@code Sort.by(...)}: {@code "placedAt"},
 * {@code "customer.name"}, {@code "total"}.
 *
 * <p>Subtotal and tax are not stored — they derive from the line items and
 * the two stored amounts (see {@code TeamDocs/SCHEMA.md}).
 *
 * <p>The table is {@code orders} because {@code order} is reserved in Postgres.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(nullable = false)
    private Instant placedAt;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    public Order(User customer, Instant placedAt) {
        this.customer = customer;
        this.placedAt = placedAt;
    }

    public Long getId() { return id; }
    public User getCustomer() { return customer; }
    public Instant getPlacedAt() { return placedAt; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getTotal() { return total; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }

    /** Sets the two stored amounts together, so they can't drift apart. */
    public void setAmounts(BigDecimal discountAmount, BigDecimal total) {
        this.discountAmount = discountAmount;
        this.total = total;
    }

    public OrderItem addItem(Item item, int quantity, BigDecimal unitPrice) {
        OrderItem line = new OrderItem(this, item, quantity, unitPrice);
        items.add(line);
        return line;
    }

    /** What customers see as the order number. Derived from the id, so it never collides. */
    public String getOrderNumber() {
        return id == null ? null : "T9-%05d".formatted(id);
    }

    public BigDecimal getSubtotal() {
        return items.stream().map(OrderItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTax() {
        return total.subtract(getSubtotal().subtract(discountAmount));
    }
}
