package edu.utsa.cs3773.shoppingwebappteam9.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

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

    // The default lets ddl-auto add the column to databases that already hold orders.
    @Enumerated(EnumType.STRING)
    @ColumnDefault("'OPEN'")
    @Column(length = 20, nullable = false)
    private OrderStatus status = OrderStatus.OPEN;

    /** When the admin marked it completed; null while open. */
    private Instant completedAt;

    /** Null for orders placed before checkout recorded addresses. */
    @Embedded
    private ShippingAddress shippingAddress;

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
    public OrderStatus getStatus() { return status; }
    public Instant getCompletedAt() { return completedAt; }
    public boolean isOpen() { return status == OrderStatus.OPEN; }
    public ShippingAddress getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(ShippingAddress shippingAddress) { this.shippingAddress = shippingAddress; }

    /** Admin Orders page only: marks the order completed (or back to open). */
    public void setStatus(OrderStatus status) {
        this.status = status;
        this.completedAt = status == OrderStatus.COMPLETED ? Instant.now() : null;
    }

    /** Sets the two stored amounts together, so they can't drift apart. */
    public void setAmounts(BigDecimal discountAmount, BigDecimal total) {
        this.discountAmount = discountAmount;
        this.total = total;
    }

    public OrderItem addItem(Item item, int quantity, BigDecimal unitPrice) {
        return addItem(item, quantity, unitPrice, null);
    }

    /** As above, recording the options the customer picked (null or "" for none). */
    public OrderItem addItem(Item item, int quantity, BigDecimal unitPrice, String options) {
        OrderItem line = new OrderItem(this, item, quantity, unitPrice, options);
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
