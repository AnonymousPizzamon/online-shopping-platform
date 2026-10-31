package edu.utsa.cs3773.shoppingwebappteam9.order;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemNotFoundException;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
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
        if (customer == null) {
            throw new IllegalArgumentException("An order needs a customer.");
        }
        if (quantitiesByItemId == null || quantitiesByItemId.isEmpty()) {
            throw new IllegalArgumentException("Cannot place an empty order.");
        }

        // Lock every row before changing any, in id order so two orders that
        // share items can't deadlock. The lock is what keeps two simultaneous
        // checkouts from both seeing the last unit and taking stock below zero.
        Map<Long, Item> items = new HashMap<>();
        for (Map.Entry<Long, Integer> line : new TreeMap<>(quantitiesByItemId).entrySet()) {
            long itemId = line.getKey();
            Integer quantity = line.getValue();
            if (quantity == null || quantity < 1) {
                throw new IllegalArgumentException("Quantity must be at least 1 for item " + itemId + ".");
            }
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
        quantitiesByItemId.forEach((itemId, quantity) -> {
            Item item = items.get(itemId);
            item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
            order.addItem(item, quantity, item.getEffectivePrice());
        });

        OrderTotals totals = OrderTotals.of(order.getSubtotal(), discount);
        order.setAmounts(totals.discountAmount(), totals.total());
        return orderRepository.save(order);
    }
}
