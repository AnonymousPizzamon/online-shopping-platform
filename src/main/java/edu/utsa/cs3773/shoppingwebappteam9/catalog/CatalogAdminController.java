package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Secured item-maintenance routes. SecurityConfig restricts every /admin/**
 * request to ADMIN users; R4 can link these pages from the admin dashboard.
 */
@Controller
@RequestMapping("/admin/items")
public class CatalogAdminController {

    private final ItemService itemService;

    public CatalogAdminController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", itemService.search("", CatalogSort.NAME));
        return "catalog/item-management";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("item", new Item());
        model.addAttribute("formAction", "/admin/items");
        return "catalog/item-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("item") Item item, BindingResult bindingResult, Model model) {
        if (!validSalePrice(item, bindingResult)) {
            model.addAttribute("formAction", "/admin/items");
            return "catalog/item-form";
        }
        item.setActive(true);
        itemService.save(item);
        return "redirect:/admin/items";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        model.addAttribute("item", itemService.getForAdministration(id));
        model.addAttribute("formAction", "/admin/items/" + id);
        return "catalog/item-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id, @Valid @ModelAttribute("item") Item submitted,
                         BindingResult bindingResult, Model model) {
        if (!validSalePrice(submitted, bindingResult)) {
            model.addAttribute("formAction", "/admin/items/" + id);
            return "catalog/item-form";
        }
        // Load the managed entity first so an edit cannot accidentally insert a second row.
        Item item = itemService.getForAdministration(id);
        item.setName(submitted.getName());
        item.setDescription(submitted.getDescription());
        item.setPrice(submitted.getPrice());
        item.setSalePrice(submitted.getSalePrice());
        item.setAvailableQuantity(submitted.getAvailableQuantity());
        item.setImageFile(submitted.getImageFile());
        item.setActive(submitted.isActive());
        itemService.save(item);
        return "redirect:/admin/items";
    }

    @PostMapping("/{id}/delete")
    public String deactivate(@PathVariable long id) {
        itemService.deactivate(id);
        return "redirect:/admin/items";
    }

    private boolean validSalePrice(Item item, BindingResult bindingResult) {
        if (item.getSalePrice() != null && item.getPrice() != null
                && item.getSalePrice().compareTo(item.getPrice()) > 0) {
            bindingResult.rejectValue("salePrice", "salePrice.aboveRegular",
                    "Sale price cannot exceed the regular price.");
        }
        return !bindingResult.hasErrors();
    }
}
