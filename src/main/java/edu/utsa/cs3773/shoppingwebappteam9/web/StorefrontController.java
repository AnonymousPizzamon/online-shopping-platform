package edu.utsa.cs3773.shoppingwebappteam9.web;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Product;
import edu.utsa.cs3773.shoppingwebappteam9.service.OrderService;
import edu.utsa.cs3773.shoppingwebappteam9.service.ProductService;
import edu.utsa.cs3773.shoppingwebappteam9.web.dto.OrderForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.HttpStatus;

@Controller
@RequestMapping("/products")
public class StorefrontController {

    private final ProductService productService;
    private final OrderService orderService;

    public StorefrontController(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping
    public String browse(Model model) {
        model.addAttribute("products", productService.findAllNewestFirst());
        return "products/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", findProduct(id));
        model.addAttribute("orderForm", new OrderForm());
        return "products/detail";
    }

    @PostMapping("/{id}/orders")
    public String placeOrder(@PathVariable Long id,
                             @Valid @ModelAttribute("orderForm") OrderForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                orderService.placeOrder(id, form);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Thanks, " + form.getBuyerName().trim() + "! Your order has been placed.");
                return "redirect:/products/" + id;
            } catch (IllegalArgumentException e) {
                bindingResult.rejectValue("quantity", "stock", e.getMessage());
            }
        }
        model.addAttribute("product", findProduct(id));
        return "products/detail";
    }

    private Product findProduct(Long id) {
        return productService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

}
