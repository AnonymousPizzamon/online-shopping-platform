package edu.utsa.cs3773.shoppingwebappteam9.cart;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemSelection;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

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

    /** Prefix of the product page's option inputs: "opt:Color" = "Red". */
    static final String OPTION_PARAM_PREFIX = "opt:";

    /**
     * Called by the catalog/item pages' "Add to cart" forms. Items with choices
     * (Color, Size, ...) send one "opt:Name" param per choice; a missing or
     * invalid one sends the shopper back to the product page with a message.
     */
    @PostMapping("/cart/add")
    public String add(@RequestParam("itemId") Long itemId,
                      @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                      @RequestParam Map<String, String> params,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        Map<String, String> chosen = new HashMap<>();
        params.forEach((name, value) -> {
            if (name.startsWith(OPTION_PARAM_PREFIX)) {
                chosen.put(name.substring(OPTION_PARAM_PREFIX.length()), value);
            }
        });
        try {
            cartService.add(session, itemId, quantity, chosen);
        } catch (ItemSelection.InvalidSelectionException e) {
            redirectAttributes.addFlashAttribute("optionError", e.getMessage());
            return "redirect:/products/" + itemId;
        }
        return "redirect:/cart";
    }

    /** Sets the quantity for a line; quantity <= 0 removes it. */
    @PostMapping("/cart/update")
    public String update(@RequestParam("line") String line,
                         @RequestParam("quantity") int quantity,
                         HttpSession session) {
        cartService.setQuantity(session, line, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam("line") String line, HttpSession session) {
        cartService.remove(session, line);
        return "redirect:/cart";
    }
}