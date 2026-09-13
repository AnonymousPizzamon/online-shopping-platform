package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Public, read-only routes for browsing and viewing active products. */
@Controller
public class CatalogController {

    private final ItemService itemService;

    public CatalogController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping("/")
    public String catalog(@RequestParam(defaultValue = "") String q,
                          @RequestParam(defaultValue = "NAME") String sort,
                          Model model) {
        // Echo the normalized filters back to Thymeleaf so controls retain their state.
        CatalogSort catalogSort = CatalogSort.fromRequest(sort);
        model.addAttribute("items", itemService.search(q, catalogSort));
        model.addAttribute("query", q);
        model.addAttribute("selectedSort", catalogSort.name());
        return "index";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("item", itemService.getActive(id));
        return "catalog/item-detail";
    }
}
