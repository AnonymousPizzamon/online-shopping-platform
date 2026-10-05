package edu.utsa.cs3773.shoppingwebappteam9.web;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.CatalogSort;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Serves the home page.
 *
 * <p>Only {@code /} lives here. Sign-in and account moved to {@code
 * auth/AuthController} (Emily) so that each route sits with the person who
 * owns the page it renders.
 */
@Controller
public class HomeController {

    private final ItemService itemService;

    public HomeController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "NAME") String sort,
                       Model model) {
        CatalogSort catalogSort = CatalogSort.fromRequest(sort);
        model.addAttribute("appName", "Team 9 Shop");
        model.addAttribute("items", itemService.search(q, catalogSort));
        model.addAttribute("query", q);
        model.addAttribute("selectedSort", catalogSort.name());
        return "index";
    }
}
