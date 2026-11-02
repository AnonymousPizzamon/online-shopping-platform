package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCodeRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * A3 — discount codes. Under /admin/**, so ADMIN only. Shoppers enter these
 * in the cart (Amir's C3), which looks them up case-insensitively. Orders
 * store the dollar amount taken off, not the code, so changing or deleting a
 * code never alters past orders.
 */
@Controller
@RequestMapping("/admin/discounts")
public class DiscountCodeController {

    private final DiscountCodeRepository discountCodeRepository;

    public DiscountCodeController(DiscountCodeRepository discountCodeRepository) {
        this.discountCodeRepository = discountCodeRepository;
    }

    @GetMapping
    public String list(Model model) {
        if (!model.containsAttribute("discountCodeForm")) {
            model.addAttribute("discountCodeForm", new DiscountCodeForm());
        }
        model.addAttribute("codes", discountCodeRepository.findAll(Sort.by("code")));
        return "admin/discounts";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("discountCodeForm") DiscountCodeForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasFieldErrors("code")
                && discountCodeRepository.findByCodeIgnoreCase(form.getCode().trim()).isPresent()) {
            bindingResult.rejectValue("code", "taken", "That code already exists");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("codes", discountCodeRepository.findAll(Sort.by("code")));
            return "admin/discounts";
        }
        DiscountCode saved = discountCodeRepository.save(new DiscountCode(form.getCode(), form.getPercentOff()));
        redirectAttributes.addFlashAttribute("successMessage",
                "Code " + saved.getCode() + " (" + saved.getPercentOff() + "% off) was created.");
        return "redirect:/admin/discounts";
    }

    @PostMapping("/{id}")
    public String updatePercent(@PathVariable long id,
                                @RequestParam(required = false) Integer percentOff,
                                RedirectAttributes redirectAttributes) {
        DiscountCode code = find(id);
        if (percentOff == null || percentOff < 1 || percentOff > 100) {
            redirectAttributes.addFlashAttribute("errorMessage", "Percent off must be between 1 and 100.");
            return "redirect:/admin/discounts";
        }
        code.setPercentOff(percentOff);
        discountCodeRepository.save(code);
        redirectAttributes.addFlashAttribute("successMessage",
                "Code " + code.getCode() + " is now " + percentOff + "% off.");
        return "redirect:/admin/discounts";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
        DiscountCode code = find(id);
        discountCodeRepository.delete(code);
        redirectAttributes.addFlashAttribute("successMessage", "Code " + code.getCode() + " was deleted.");
        return "redirect:/admin/discounts";
    }

    private DiscountCode find(long id) {
        return discountCodeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Discount code not found"));
    }
}
