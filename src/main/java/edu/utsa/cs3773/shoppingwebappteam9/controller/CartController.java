package edu.utsa.cs3773.shoppingwebappteam9.controller;

import edu.utsa.cs3773.shoppingwebappteam9.model.CartItem;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * R3 - Cart & Checkout (Week 2 frontend sprint).
 *
 * Rule 1: mock data only - no JPA, no database. To make the quantity
 * +/- and Remove buttons actually clickable (rather than cosmetic), the mock
 * cart lives in the HTTP session for the duration of the browser session.
 * This is still fake data with no persistence: restart the app, or open a
 * new session, and it resets to the three seed items below.
 *
 * Weeks 3-6 replace this session list with a real session/DB-backed cart and
 * a real discount_codes lookup (coordinate that shape with Amir/R4 - discount
 * codes and sale items are created in admin and consumed here).
 */
@Controller
public class CartController {

    private static final String SESSION_CART_KEY = "mockCart";
    private static final double TAX_RATE = 0.0825;

    // --- Mock data -------------------------------------------------------

    private List<CartItem> seedCartItems() {
        List<CartItem> items = new ArrayList<>();
        items.add(new CartItem(1L, "Wireless Mouse", "mouse.jpg", 24.99, null, 2));
        items.add(new CartItem(2L, "Mechanical Keyboard", "keyboard.jpg", 89.99, 69.99, 1));
        items.add(new CartItem(3L, "USB-C Hub", "hub.jpg", 34.50, null, 1));
        return items;
    }

    @SuppressWarnings("unchecked")
    private List<CartItem> getSessionCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = seedCartItems();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    private double subtotal(List<CartItem> items) {
        return items.stream().mapToDouble(CartItem::getLineTotal).sum();
    }

    private void addCartModel(Model model, List<CartItem> items, String discountCode,
                               double discountAmount, boolean discountInvalid) {
        double subtotal = subtotal(items);
        double taxableAmount = subtotal - discountAmount;
        double tax = taxableAmount * TAX_RATE;
        double total = taxableAmount + tax;

        model.addAttribute("cartItems", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discountCode", discountCode);
        model.addAttribute("discountAmount", discountAmount);
        model.addAttribute("discountInvalid", discountInvalid);
        model.addAttribute("taxRate", TAX_RATE);
        model.addAttribute("tax", tax);
        model.addAttribute("total", total);
    }

    // --- Cart --------------------------------------------------------------

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        addCartModel(model, getSessionCart(session), null, 0.0, false);
        return "cart";
    }

    /**
     * Increment/decrement quantity for one line item. Quantity never drops
     * below 1 here - going to 0 is what the Remove button is for.
     */
    @PostMapping("/cart/update")
    public String updateQuantity(@RequestParam("itemId") Long itemId,
                                  @RequestParam("action") String action,
                                  HttpSession session, Model model) {
        List<CartItem> items = getSessionCart(session);
        for (CartItem item : items) {
            if (item.getId().equals(itemId)) {
                if ("increment".equals(action)) {
                    item.setQuantity(item.getQuantity() + 1);
                } else if ("decrement".equals(action)) {
                    item.setQuantity(Math.max(1, item.getQuantity() - 1));
                }
                break;
            }
        }
        addCartModel(model, items, null, 0.0, false);
        return "cart";
    }

    @PostMapping("/cart/remove")
    public String removeItem(@RequestParam("itemId") Long itemId, HttpSession session, Model model) {
        List<CartItem> items = getSessionCart(session);
        items.removeIf(item -> item.getId().equals(itemId));
        addCartModel(model, items, null, 0.0, false);
        return "cart";
    }

    @PostMapping("/cart/discount")
    public String applyDiscount(@RequestParam("code") String code, HttpSession session, Model model) {
        List<CartItem> items = getSessionCart(session);

        // Mock validation only. "TEAM9" is the one code that "works" so the
        // happy path is clickable. Sprint 2 replaces this with a real lookup
        // against discount_codes (shape agreed with Amir/R4 in Week 1).
        boolean valid = "TEAM9".equalsIgnoreCase(code);
        double discountAmount = valid ? subtotal(items) * 0.10 : 0.0;
        boolean invalidCode = !valid && code != null && !code.isBlank();

        addCartModel(model, items, code, discountAmount, invalidCode);
        return "cart";
    }

    // --- Checkout ------------------------------------------------------------

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        List<CartItem> items = getSessionCart(session);
        double subtotal = subtotal(items);
        double discountAmount = 0.0; // carrying an applied code into checkout is Sprint 1 work
        double taxableAmount = subtotal - discountAmount;
        double tax = taxableAmount * TAX_RATE;
        double total = taxableAmount + tax;

        model.addAttribute("cartItems", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discountAmount", discountAmount);
        model.addAttribute("tax", tax);
        model.addAttribute("total", total);
        return "checkout";
    }

    /**
     * POST -> redirect -> GET. This does two things a plain forward doesn't:
     * (1) the browser's URL actually changes to /order-summary, and
     * (2) refreshing the confirmation page just re-GETs /order-summary
     *     instead of re-submitting the order form, so it can't double-charge
     *     an already-emptied cart.
     * Order data can't be passed as normal model attributes across a
     * redirect (they don't survive it) - RedirectAttributes.addFlashAttribute
     * stores them for exactly one subsequent request instead.
     */
    @PostMapping("/checkout/place-order")
    public String placeOrder(HttpSession session, RedirectAttributes redirectAttributes) {
        // Mock order placement - no persistence yet. Sprint 2 creates a real
        // Order + OrderItems and a real order number sequence.

        // 1. Snapshot the cart and totals FIRST, before anything touches the
        //    session. These are plain local values now, independent of
        //    whatever the session cart does next.
        final List<CartItem> orderItems = new ArrayList<>(getSessionCart(session));
        final double orderSubtotal = subtotal(orderItems);
        final double orderTax = orderSubtotal * TAX_RATE;
        final double orderTotal = orderSubtotal + orderTax;
        final String orderNumber = "T9-" + (10000 + (System.currentTimeMillis() % 89999));

        // 2. Stash the snapshot as flash attributes so the redirect target
        //    (GET /order-summary, below) can read them on the next request.
        redirectAttributes.addFlashAttribute("orderNumber", orderNumber);
        redirectAttributes.addFlashAttribute("cartItems", orderItems);
        redirectAttributes.addFlashAttribute("subtotal", orderSubtotal);
        redirectAttributes.addFlashAttribute("tax", orderTax);
        redirectAttributes.addFlashAttribute("total", orderTotal);

        // 3. Only now clear the session cart, so a fresh /cart visit shows
        //    the empty state. Sprint 2 replaces this with a real order write.
        session.setAttribute(SESSION_CART_KEY, new ArrayList<CartItem>());

        return "redirect:/order-summary";
    }

    /**
     * Renders the confirmation page after the redirect above. If someone
     * hits this URL directly (no flash data - e.g. bookmarked it, or
     * refreshed after the flash attributes were already consumed), there's
     * no order to show, so send them back to the cart instead of rendering
     * an empty confirmation.
     */
    @GetMapping("/order-summary")
    public String orderSummary(Model model) {
        if (!model.containsAttribute("orderNumber")) {
            return "redirect:/cart";
        }
        return "order-summary";
    }
}