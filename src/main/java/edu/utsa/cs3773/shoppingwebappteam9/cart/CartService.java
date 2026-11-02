package edu.utsa.cs3773.shoppingwebappteam9.cart;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemNotFoundException;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemSelection;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemService;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCodeRepository;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderLine;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderTotals;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * R3 - cart logic. The session holds ONLY line key -> quantity (and the applied
 * discount code string); everything shown to the customer is looked up from
 * the real catalog on each request. A line key is the item id plus the options
 * the customer picked ("12|Color: Red"), so a red and a blue mug are two lines. The cart does not reserve stock (D1) -
 * quantities are capped to available stock for UX, but placeOrder is the
 * real guard.
 */
@Service
public class CartService {

    // Renamed from "cart" when lines gained options, so a session holding the
    // old id -> quantity map is simply ignored instead of failing to cast.
    static final String SESSION_CART_KEY = "cartLines";
    static final String SESSION_DISCOUNT_KEY = "cartDiscountCode";

    private final ItemService itemService;
    private final DiscountCodeRepository discountCodeRepository;

    public CartService(ItemService itemService, DiscountCodeRepository discountCodeRepository) {
        this.itemService = itemService;
        this.discountCodeRepository = discountCodeRepository;
    }

    /** Everything a cart/checkout page needs to render. */
    public record CartSummary(List<CartItem> items, OrderTotals totals, DiscountCode discount,
                              boolean itemsRemoved) {
        public boolean isEmpty() { return items.isEmpty(); }
    }

    // --- Session access ------------------------------------------------------

    @SuppressWarnings("unchecked")
    private Map<String, Integer> cartMap(HttpSession session) {
        Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    static String lineKey(Long itemId, String options) {
        return itemId + "|" + (options == null ? "" : options);
    }

    private static Long itemIdOf(String lineKey) {
        return Long.valueOf(lineKey.substring(0, lineKey.indexOf('|')));
    }

    private static String optionsOf(String lineKey) {
        return lineKey.substring(lineKey.indexOf('|') + 1);
    }

    /** The cart as order lines, in the order they were added (for placeOrder). */
    public List<OrderLine> getLines(HttpSession session) {
        List<OrderLine> lines = new ArrayList<>();
        cartMap(session).forEach((key, quantity) ->
                lines.add(new OrderLine(itemIdOf(key), quantity, optionsOf(key))));
        return lines;
    }

    /** Copy of item id -> total quantity across that item's lines, in insertion order. */
    public Map<Long, Integer> getQuantitiesByItemId(HttpSession session) {
        Map<Long, Integer> totals = new LinkedHashMap<>();
        cartMap(session).forEach((key, quantity) -> totals.merge(itemIdOf(key), quantity, Integer::sum));
        return totals;
    }

    public boolean isEmpty(HttpSession session) {
        return cartMap(session).isEmpty();
    }

    /** Missing, deactivated or deleted items come back as null. */
    private Item findActive(Long itemId) {
        try {
            return itemService.getActive(itemId);
        } catch (ItemNotFoundException e) {
            // Deactivated or deleted since it was added; callers drop the line.
            return null;
        }
    }

    /** How many of this item the other lines of the cart already hold. */
    private int inOtherLines(Map<String, Integer> cart, Long itemId, String exceptKey) {
        return cart.entrySet().stream()
                .filter(e -> !e.getKey().equals(exceptKey) && itemIdOf(e.getKey()).equals(itemId))
                .mapToInt(Map.Entry::getValue)
                .sum();
    }

    // --- Mutations -----------------------------------------------------------

    /** Adds an item with no choices (see the overload for items that have them). */
    public void add(HttpSession session, Long itemId, int quantity) {
        add(session, itemId, quantity, Map.of());
    }

    /**
     * Adds quantity (default handled by caller) of the item with the options
     * the customer picked, capped to available stock across all its lines.
     *
     * @param chosen field name -> picked value, e.g. "Color" -> "Red"
     * @throws ItemSelection.InvalidSelectionException if a choice is missing or invalid
     */
    public void add(HttpSession session, Long itemId, int quantity, Map<String, String> chosen) {
        int toAdd = Math.max(1, quantity);
        Item item = findActive(itemId);
        if (item == null) {
            return;
        }
        String key = lineKey(itemId, ItemSelection.describe(item, chosen));
        Map<String, Integer> cart = cartMap(session);
        int room = item.getAvailableQuantity() - inOtherLines(cart, itemId, key);
        int desired = Math.min(cart.getOrDefault(key, 0) + toAdd, room);
        if (desired >= 1) {
            cart.put(key, desired);
        }
    }

    /** Sets a line's quantity; <= 0 (or an inactive/out-of-stock item) removes the line. */
    public void setQuantity(HttpSession session, String lineKey, int quantity) {
        Map<String, Integer> cart = cartMap(session);
        if (quantity <= 0 || !cart.containsKey(lineKey)) {
            cart.remove(lineKey);
            return;
        }
        Long itemId = itemIdOf(lineKey);
        Item item = findActive(itemId);
        if (item == null) {
            cart.remove(lineKey);
            return;
        }
        int capped = Math.min(quantity, item.getAvailableQuantity() - inOtherLines(cart, itemId, lineKey));
        if (capped >= 1) {
            cart.put(lineKey, capped);
        } else {
            cart.remove(lineKey);
        }
    }

    public void remove(HttpSession session, String lineKey) {
        cartMap(session).remove(lineKey);
    }

    /** Empties the cart and forgets the applied discount code. */
    public void clear(HttpSession session) {
        session.removeAttribute(SESSION_CART_KEY);
        session.removeAttribute(SESSION_DISCOUNT_KEY);
    }

    // --- Discount code (kept in session alongside the cart) --------------------

    public void setDiscountCode(HttpSession session, String code) {
        if (code == null || code.isBlank()) {
            session.removeAttribute(SESSION_DISCOUNT_KEY);
        } else {
            session.setAttribute(SESSION_DISCOUNT_KEY, code);
        }
    }

    /**
     * Re-validates the stored code against the DB each time, so a code an admin
     * deleted stops applying. Returns null when none/invalid.
     */
    public DiscountCode resolveDiscount(HttpSession session) {
        String code = (String) session.getAttribute(SESSION_DISCOUNT_KEY);
        if (code == null) {
            return null;
        }
        DiscountCode discount = discountCodeRepository.findByCodeIgnoreCase(code).orElse(null);
        if (discount == null) {
            session.removeAttribute(SESSION_DISCOUNT_KEY);
        }
        return discount;
    }

    // --- Rendering ---------------------------------------------------------------

    /**
     * Looks up every cart entry from the real catalog. Entries whose item is no
     * longer active are pruned from the session and flagged via itemsRemoved.
     */
    public CartSummary summarize(HttpSession session) {
        Map<String, Integer> cart = cartMap(session);
        List<CartItem> lines = new ArrayList<>();
        boolean removed = false;
        BigDecimal subtotal = BigDecimal.ZERO;

        Iterator<Map.Entry<String, Integer>> it = cart.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            Item item = findActive(itemIdOf(entry.getKey()));
            if (item == null) {
                it.remove();
                removed = true;
                continue;
            }
            CartItem line = CartItem.from(item, entry.getValue(), optionsOf(entry.getKey()));
            lines.add(line);
            subtotal = subtotal.add(line.getLineTotal());
        }

        DiscountCode discount = resolveDiscount(session);
        OrderTotals totals = OrderTotals.of(subtotal, discount);
        return new CartSummary(lines, totals, discount, removed);
    }
}