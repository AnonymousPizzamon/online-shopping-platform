package edu.utsa.cs3773.shoppingwebappteam9.admin;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Site appearance: the store's name and colors. Under /admin/**, so ADMIN only. */
@Controller
@RequestMapping("/admin/appearance")
public class AppearanceController {

    private final SiteSettingsService siteSettingsService;

    public AppearanceController(SiteSettingsService siteSettingsService) {
        this.siteSettingsService = siteSettingsService;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("appearanceForm", AppearanceForm.from(siteSettingsService.current()));
        model.addAttribute("fonts", SiteSettings.Font.values());
        return "admin/appearance";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("appearanceForm") AppearanceForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("fonts", SiteSettings.Font.values());
            return "admin/appearance";
        }
        siteSettingsService.save(form);
        redirectAttributes.addFlashAttribute("successMessage", "Site appearance saved.");
        return "redirect:/admin/appearance";
    }

    @PostMapping("/reset")
    public String reset(RedirectAttributes redirectAttributes) {
        siteSettingsService.reset();
        redirectAttributes.addFlashAttribute("successMessage", "Site appearance reset to the defaults.");
        return "redirect:/admin/appearance";
    }
}
