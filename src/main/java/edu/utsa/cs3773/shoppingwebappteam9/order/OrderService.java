package edu.utsa.cs3773.shoppingwebappteam9.order;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemNotFoundException;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.ShippingAddress;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Turns a cart into a stored order. The seam with checkout (R3) is
 * {@link #placeOrder}; everything past that call is R5's.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final EntityManager entityManager;

    public OrderService(OrderRepository orderRepository, EntityManager entityManager) {
        this.orderRepository = orderRepository;
        this.entityManager = entityManager;
    }

    /**
     * Places an order and takes the stock for it (decision D1), all or nothing.
     *
     * <p>The cart is passed as item ids and quantities only. Prices are read
     * from the database here, at the item's current effective price, so what
     * gets stored can't be a stale or edited copy of what the cart displayed.
     *
     * @param quantitiesByItemId item id → quantity, each at least 1; lines are
     *        stored in this map's iteration order
     * @param customer the signed-in user placing the order
     * @param discount the applied code, or {@code null}
     * @return the saved order, with its id and order number
     * @throws InsufficientStockException if any line exceeds what's available;
     *         nothing is written and no stock is taken
     * @throws ItemNotFoundException if an item id doesn't exist
     * @throws IllegalArgumentException if the cart is empty or a quantity is below 1
     */
    @Transactional
    public Order placeOrder(Map<Long, Integer> quantitiesByItemId, User customer, DiscountCode discount) {
        return placeOrder(quantitiesByItemId, customer, discount, null);
    }

    /** As above, also recording where the order ships (null if unknown). */
    @Transactional
    public Order placeOrder(Map<Long, Integer> quantitiesByItemId, User customer, DiscountCode discount,
                            ShippingAddress shippingAddress) {
        if (quantitiesByItemId == null) {
            throw new IllegalArgumentException("Cannot place an empty order.");
        }
        List<OrderLine> lines = new ArrayList<>();
        quantitiesByItemId.forEach((itemId, quantity) ->
                lines.add(new OrderLine(itemId, quantity == null ? 0 : quantity, null)));
        return placeOrder(lines, customer, discount, shippingAddress);
    }

    /**
     * Places an order from cart lines, each of which may carry the options the
     * customer picked. Several lines can share an item (a red one and a blue
     * one); stock is checked against their combined quantity. Otherwise the
     * same all-or-nothing rules as above.
     */
    @Transactional
    public Order placeOrder(List<OrderLine> lines, User customer, DiscountCode discount,
                            ShippingAddress shippingAddress) {
        if (customer == null) {
            throw new IllegalArgumentException("An order needs a customer.");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Cannot place an empty order.");
        }

        Map<Long, Integer> totalByItemId = new TreeMap<>();
        for (OrderLine line : lines) {
            if (line.quantity() < 1) {
                throw new IllegalArgumentException("Quantity must be at least 1 for item " + line.itemId() + ".");
            }
            totalByItemId.merge(line.itemId(), line.quantity(), Integer::sum);
        }

        // Lock every row before changing any, in id order so two orders that
        // share items can't deadlock. The lock is what keeps two simultaneous
        // checkouts from both seeing the last unit and taking stock below zero.
        Map<Long, Item> items = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : totalByItemId.entrySet()) {
            long itemId = entry.getKey();
            int quantity = entry.getValue();
            Item item = entityManager.find(Item.class, itemId, LockModeType.PESSIMISTIC_WRITE);
            if (item == null) {
                throw new ItemNotFoundException(itemId);
            }
            int available = item.isActive() ? item.getAvailableQuantity() : 0;
            if (quantity > available) {
                throw new InsufficientStockException(item, quantity, available);
            }
            items.put(itemId, item);
        }

        // Every line checked out; only now does anything change.
        Order order = new Order(customer, Instant.now());
        totalByItemId.forEach((itemId, quantity) -> {
            Item item = items.get(itemId);
            item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
        });
        for (OrderLine line : lines) {
            Item item = items.get(line.itemId());
            order.addItem(item, line.quantity(), item.getEffectivePrice(), line.options());
        }

        OrderTotals totals = OrderTotals.of(order.getSubtotal(), discount);
        order.setAmounts(totals.discountAmount(), totals.total());
        order.setShippingAddress(shippingAddress);
        return orderRepository.save(order);
    }
}
