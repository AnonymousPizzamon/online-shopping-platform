package edu.utsa.cs3773.shoppingwebappteam9.cart;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * R3 - Cart. Login is required (D6): /cart/** is intentionally NOT on the
 * public list in SecurityConfig. Mutating endpoints are POST -> redirect -> GET
 * so refreshing /cart never re-submits a form.
 */
@Controller
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        CartService.CartSummary summary = cartService.summarize(session);
        model.addAttribute("cartItems", summary.items());
        model.addAttribute("totals", summary.totals());
        model.addAttribute("discountCode", summary.discount() != null ? summary.discount().getCode() : null);
        model.addAttribute("itemsRemoved", summary.itemsRemoved());
        // "discountInvalid" arrives as a flash attribute from /checkout/apply-discount.
        return "cart";
    }

    /** Called by the catalog/item pages' "Add to cart" forms. */
    @PostMapping("/cart/add")
    public String add(@RequestParam("itemId") Long itemId,
                      @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                      HttpSession session) {
        cartService.add(session, itemId, quantity);
        return "redirect:/cart";
    }

    /** Sets the quantity for a line; quantity <= 0 removes it. */
    @PostMapping("/cart/update")
    public String update(@RequestParam("itemId") Long itemId,
                         @RequestParam("quantity") int quantity,
                         HttpSession session) {
        cartService.setQuantity(session, itemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam("itemId") Long itemId, HttpSession session) {
        cartService.remove(session, itemId);
        return "redirect:/cart";
    }
}