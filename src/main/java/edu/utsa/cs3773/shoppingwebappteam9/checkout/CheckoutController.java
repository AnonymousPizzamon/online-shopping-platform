package edu.utsa.cs3773.shoppingwebappteam9.checkout;

import edu.utsa.cs3773.shoppingwebappteam9.cart.CartService;
import edu.utsa.cs3773.shoppingwebappteam9.order.InsufficientStockException;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.ShippingAddress;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * R3 - Checkout. Replaces the mock /order-summary flow: on success we redirect
 * to the real confirmation page at /orders/{id} (R5).
 */
@Controller
public class CheckoutController {

    private final CartService cartService;
    private final CheckoutService checkoutService;

    public CheckoutController(CartService cartService, CheckoutService checkoutService) {
        this.cartService = cartService;
        this.checkoutService = checkoutService;
    }

    private void addSummary(Model model, CartService.CartSummary summary) {
        model.addAttribute("cartItems", summary.items());
        model.addAttribute("totals", summary.totals());
        model.addAttribute("discountCode", summary.discount() != null ? summary.discount().getCode() : null);
        model.addAttribute("itemsRemoved", summary.itemsRemoved());
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        CartService.CartSummary summary = cartService.summarize(session);
        if (summary.isEmpty()) {
            return "redirect:/cart";
        }
        addSummary(model, summary);
        // "discountInvalid" arrives as a flash attribute from apply-discount.
        return "checkout";
    }

    /**
     * Validates the entered code. returnTo ("cart" or "checkout", default
     * checkout) lets the cart page's discount box reuse this endpoint.
     */
    @PostMapping("/checkout/apply-discount")
    public String applyDiscount(@RequestParam("code") String code,
                                @RequestParam(value = "returnTo", defaultValue = "checkout") String returnTo,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (!checkoutService.applyDiscount(session, code)) {
            redirectAttributes.addFlashAttribute("discountInvalid", true);
        }
        return "cart".equals(returnTo) ? "redirect:/cart" : "redirect:/checkout";
    }

    @PostMapping("/checkout/place-order")
    public String placeOrder(@RequestParam(defaultValue = "") String fullName,
                             @RequestParam(defaultValue = "") String street,
                             @RequestParam(defaultValue = "") String city,
                             @RequestParam(defaultValue = "") String state,
                             @RequestParam(defaultValue = "") String zip,
                             HttpSession session, Authentication authentication, Model model) {
        if (cartService.isEmpty(session)) {
            return "redirect:/cart";
        }
        ShippingAddress address = new ShippingAddress(fullName, street, city, state, zip);
        if (address.problem() != null) {
            // The form re-fills itself from the submitted params.
            addSummary(model, cartService.summarize(session));
            model.addAttribute("addressError", address.problem());
            return "checkout";
        }
        try {
            Order order = checkoutService.placeOrder(session, authentication.getName(), address);
            return "redirect:/orders/" + order.getId();
        } catch (InsufficientStockException e) {
            // Nothing was written and the cart is untouched. Re-render checkout
            // with a friendly message instead of a stack trace.
            addSummary(model, cartService.summarize(session));
            model.addAttribute("stockErrorItem", e.getItemName());
            model.addAttribute("stockErrorAvailable", e.getAvailable());
            return "checkout";
        }
    }
}