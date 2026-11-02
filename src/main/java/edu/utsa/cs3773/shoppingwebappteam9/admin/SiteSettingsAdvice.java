package edu.utsa.cs3773.shoppingwebappteam9.admin;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Gives every page ${site}, which fragments/layout.html uses for the store name and colors. */
@ControllerAdvice
public class SiteSettingsAdvice {

    // A provider, not the service itself: @WebMvcTest slices load this advice
    // without any services, and then the pages just get the default look.
    private final ObjectProvider<SiteSettingsService> siteSettingsService;

    public SiteSettingsAdvice(ObjectProvider<SiteSettingsService> siteSettingsService) {
        this.siteSettingsService = siteSettingsService;
    }

    @ModelAttribute("site")
    public SiteSettings site() {
        SiteSettingsService service = siteSettingsService.getIfAvailable();
        return service != null ? service.current() : new SiteSettings();
    }
}
