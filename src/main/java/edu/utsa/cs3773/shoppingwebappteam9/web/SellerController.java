package edu.utsa.cs3773.shoppingwebappteam9.web;

import edu.utsa.cs3773.shoppingwebappteam9.domain.OrderStatus;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Product;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Seller;
import edu.utsa.cs3773.shoppingwebappteam9.repository.SellerRepository;
import edu.utsa.cs3773.shoppingwebappteam9.service.OrderService;
import edu.utsa.cs3773.shoppingwebappteam9.service.ProductService;
import edu.utsa.cs3773.shoppingwebappteam9.web.dto.ProductForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/seller")
public class SellerController {

    private final ProductService productService;
    private final OrderService orderService;
    private final SellerRepository sellerRepository;

    public SellerController(ProductService productService, OrderService orderService,
                            SellerRepository sellerRepository) {
        this.productService = productService;
        this.orderService = orderService;
        this.sellerRepository = sellerRepository;
    }

    @GetMapping("/listings")
    public String listMyListings(Model model, Authentication authentication) {
        Seller seller = currentSeller(authentication);
        model.addAttribute("products", productService.findForSeller(seller));
        return "seller/listings";
    }

    @GetMapping("/listings/new")
    public String newListingForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        return "seller/new-listing";
    }

    @PostMapping("/listings")
    public String createListing(@Valid @ModelAttribute("productForm") ProductForm form,
                                 BindingResult bindingResult,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) throws IOException {
        if (bindingResult.hasErrors()) {
            return "seller/new-listing";
        }

        Seller seller = currentSeller(authentication);
        Product saved = productService.createListing(form, seller);
        redirectAttributes.addFlashAttribute("successMessage",
                "Listing \"" + saved.getTitle() + "\" was published!");
        return "redirect:/seller/listings";
    }

    @GetMapping("/orders")
    public String listMyOrders(@RequestParam(defaultValue = "open") String status,
                               @RequestParam(defaultValue = "newest") String sort,
                               Model model,
                               Authentication authentication) {
        Seller seller = currentSeller(authentication);
        OrderStatus orderStatus = "completed".equalsIgnoreCase(status) ? OrderStatus.COMPLETED : OrderStatus.OPEN;
        boolean newestFirst = normalizeSort(sort).equals("newest");

        model.addAttribute("orders", orderService.findForSeller(seller, orderStatus, newestFirst));
        model.addAttribute("status", orderStatus.name().toLowerCase());
        model.addAttribute("sort", newestFirst ? "newest" : "oldest");
        model.addAttribute("openCount", orderService.countForSeller(seller, OrderStatus.OPEN));
        model.addAttribute("completedCount", orderService.countForSeller(seller, OrderStatus.COMPLETED));
        return "seller/orders";
    }

    @PostMapping("/orders/{id}/complete")
    public String completeOrder(@PathVariable Long id,
                                @RequestParam(defaultValue = "newest") String sort,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        orderService.updateStatus(id, currentSeller(authentication), OrderStatus.COMPLETED);
        redirectAttributes.addFlashAttribute("successMessage", "Order #" + id + " marked as complete.");
        return "redirect:/seller/orders?status=open&sort=" + normalizeSort(sort);
    }

    @PostMapping("/orders/{id}/reopen")
    public String reopenOrder(@PathVariable Long id,
                              @RequestParam(defaultValue = "newest") String sort,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        orderService.updateStatus(id, currentSeller(authentication), OrderStatus.OPEN);
        redirectAttributes.addFlashAttribute("successMessage", "Order #" + id + " moved back to open.");
        return "redirect:/seller/orders?status=completed&sort=" + normalizeSort(sort);
    }

    private static String normalizeSort(String sort) {
        return "oldest".equalsIgnoreCase(sort) ? "oldest" : "newest";
    }

    private Seller currentSeller(Authentication authentication) {
        return sellerRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user has no matching seller record: " + authentication.getName()));
    }

}
