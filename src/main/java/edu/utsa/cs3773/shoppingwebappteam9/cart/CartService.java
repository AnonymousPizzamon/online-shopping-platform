package edu.utsa.cs3773.shoppingwebappteam9.cart;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemService;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCodeRepository;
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
 * R3 - cart logic. The session holds ONLY item id -> quantity (and the applied
 * discount code string); everything shown to the customer is looked up from
 * the real catalog on each request. The cart does not reserve stock (D1) -
 * quantities are capped to available stock for UX, but placeOrder is the
 * real guard.
 */
@Service
public class CartService {

    static final String SESSION_CART_KEY = "cart";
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
    private Map<Long, Integer> cartMap(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    /** Copy of item id -> quantity, in insertion order (for placeOrder). */
    public Map<Long, Integer> getQuantitiesByItemId(HttpSession session) {
        return new LinkedHashMap<>(cartMap(session));
    }

    public boolean isEmpty(HttpSession session) {
        return cartMap(session).isEmpty();
    }

    /** ItemService.getActive(id) returns the Item directly; null means missing/inactive. */
    private Item findActive(Long itemId) {
        return itemService.getActive(itemId);
    }

    // --- Mutations -----------------------------------------------------------

    /** Adds quantity (default handled by caller), capped to available stock. */
    public void add(HttpSession session, Long itemId, int quantity) {
        int toAdd = Math.max(1, quantity);
        Item item = findActive(itemId);
        if (item == null) {
            return;
        }
        Map<Long, Integer> cart = cartMap(session);
        int desired = Math.min(cart.getOrDefault(itemId, 0) + toAdd, item.getAvailableQuantity());
        if (desired >= 1) {
            cart.put(itemId, desired);
        }
    }

    /** Sets quantity; <= 0 (or an inactive/out-of-stock item) removes the line. */
    public void setQuantity(HttpSession session, Long itemId, int quantity) {
        Map<Long, Integer> cart = cartMap(session);
        if (quantity <= 0) {
            cart.remove(itemId);
            return;
        }
        Item item = findActive(itemId);
        if (item == null || !cart.containsKey(itemId)) {
            cart.remove(itemId);
            return;
        }
        int capped = Math.min(quantity, item.getAvailableQuantity());
        if (capped >= 1) {
            cart.put(itemId, capped);
        } else {
            cart.remove(itemId);
        }
    }

    public void remove(HttpSession session, Long itemId) {
        cartMap(session).remove(itemId);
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
        Map<Long, Integer> cart = cartMap(session);
        List<CartItem> lines = new ArrayList<>();
        boolean removed = false;
        BigDecimal subtotal = BigDecimal.ZERO;

        Iterator<Map.Entry<Long, Integer>> it = cart.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, Integer> entry = it.next();
            Item item = findActive(entry.getKey());
            if (item == null) {
                it.remove();
                removed = true;
                continue;
            }
            CartItem line = CartItem.from(item, entry.getValue());
            lines.add(line);
            subtotal = subtotal.add(line.getLineTotal());
        }

        DiscountCode discount = resolveDiscount(session);
        OrderTotals totals = OrderTotals.of(subtotal, discount);
        return new CartSummary(lines, totals, discount, removed);
    }
}