package edu.utsa.cs3773.shoppingwebappteam9.checkout;

import edu.utsa.cs3773.shoppingwebappteam9.cart.CartService;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCodeRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import edu.utsa.cs3773.shoppingwebappteam9.domain.UserRepository;
import edu.utsa.cs3773.shoppingwebappteam9.order.InsufficientStockException;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.ShippingAddress;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderLine;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * R3 - Checkout logic. Does NOT decrement stock: placeOrder does that itself
 * (D1), so decrementing here would remove stock twice. No payment handling -
 * the order is placed, not paid for. The shipping address is recorded on the
 * order for the admin's order details page; nothing is actually shipped.
 */
@Service
public class CheckoutService {

    private final CartService cartService;
    private final DiscountCodeRepository discountCodeRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;

    public CheckoutService(CartService cartService,
                           DiscountCodeRepository discountCodeRepository,
                           UserRepository userRepository,
                           OrderService orderService) {
        this.cartService = cartService;
        this.discountCodeRepository = discountCodeRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
    }

    /**
     * Validates the entered code and, if real, stores it in the session
     * alongside the cart. A blank entry clears any applied code (valid).
     * An unknown code returns false and leaves the previously applied code alone.
     */
    public boolean applyDiscount(HttpSession session, String code) {
        if (code == null || code.isBlank()) {
            cartService.setDiscountCode(session, null);
            return true;
        }
        Optional<DiscountCode> found = discountCodeRepository.findByCodeIgnoreCase(code.trim());
        if (found.isEmpty()) {
            return false;
        }
        cartService.setDiscountCode(session, found.get().getCode());
        return true;
    }

    /**
     * Places the order for the logged-in customer. On success the cart and
     * discount are cleared. On InsufficientStockException nothing was written,
     * and the cart is left exactly as it was.
     */
    public Order placeOrder(HttpSession session, String username, ShippingAddress shippingAddress)
            throws InsufficientStockException {
        List<OrderLine> lines = cartService.getLines(session);
        if (lines.isEmpty()) {
            throw new IllegalStateException("Cannot place an order with an empty cart.");
        }
        User customer = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No user found for " + username));
        DiscountCode discount = cartService.resolveDiscount(session); // may be null

        Order order = orderService.placeOrder(lines, customer, discount, shippingAddress);

        cartService.clear(session);
        return order;
    }
}