package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

/** My Listings. Under /admin/**, so SecurityConfig already limits it to ADMIN users. */
@Controller
@RequestMapping("/admin/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", listingService.findAll());
        return "admin/listings";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("listingForm", new ListingForm());
        return "admin/listing-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("listingForm") ListingForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) throws IOException {
        checkExtras(form, bindingResult);
        if (bindingResult.hasErrors()) {
            return "admin/listing-form";
        }
        Item saved = listingService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Listing \"" + saved.getName() + "\" was published!");
        return "redirect:/admin/listings";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        Item item = listingService.find(id);
        model.addAttribute("item", item);
        model.addAttribute("listingForm", ListingForm.from(item));
        return "admin/listing-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute("listingForm") ListingForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) throws IOException {
        checkExtras(form, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("item", listingService.find(id));
            return "admin/listing-form";
        }
        Item saved = listingService.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Listing \"" + saved.getName() + "\" was updated.");
        return "redirect:/admin/listings";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable long id, RedirectAttributes redirectAttributes) {
        Item item = listingService.setActive(id, false);
        redirectAttributes.addFlashAttribute("successMessage",
                "Listing \"" + item.getName() + "\" was deactivated and is hidden from shoppers.");
        return "redirect:/admin/listings";
    }

    @PostMapping("/{id}/activate")
    public String activate(@PathVariable long id, RedirectAttributes redirectAttributes) {
        Item item = listingService.setActive(id, true);
        redirectAttributes.addFlashAttribute("successMessage",
                "Listing \"" + item.getName() + "\" is back in the store.");
        return "redirect:/admin/listings";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
        String name = listingService.find(id).getName();
        try {
            boolean removed = listingService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", removed
                    ? "Listing \"" + name + "\" was deleted."
                    : "Listing \"" + name + "\" was deleted. Past orders still show it.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/listings";
    }

    /** Checks the rules bean validation can't: custom fields, and a sale price below the price. */
    private static void checkExtras(ListingForm form, BindingResult bindingResult) {
        String fieldProblem = form.fieldProblem();
        if (fieldProblem != null) {
            bindingResult.reject("fields.invalid", fieldProblem);
        }
        if (form.getSalePrice() != null && form.getPrice() != null
                && form.getSalePrice().compareTo(form.getPrice()) >= 0) {
            bindingResult.rejectValue("salePrice", "salePrice.notLower",
                    "Sale price must be lower than the regular price");
        }
    }
}
