package edu.utsa.cs3773.shoppingwebappteam9.order;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/**
 * The confirmation page a customer lands on after placing an order. Checkout
 * redirects here with {@code "redirect:/orders/" + order.getId()} — a redirect
 * rather than a forward, so refreshing the page can't place the order twice.
 */
@Controller
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/orders/{id}")
    public String confirmation(@PathVariable long id, Authentication authentication, Model model) {
        // Someone else's order is a 404, not a 403, so order ids can't be probed.
        Order order = orderRepository.findDetailedById(id)
                .filter(o -> canView(o, authentication))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("order", order);
        return "order-confirmation";
    }

    private static boolean canView(Order order, Authentication authentication) {
        if (authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            return true;
        }
        return order.getCustomer().getUsername().equals(authentication.getName());
    }
}
