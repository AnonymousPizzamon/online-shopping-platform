package edu.utsa.cs3773.shoppingwebappteam9.admin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads and saves the single {@link SiteSettings} row. */
@Service
public class SiteSettingsService {

    private final SiteSettingsRepository repository;

    public SiteSettingsService(SiteSettingsRepository repository) {
        this.repository = repository;
    }

    /** The saved settings, or the defaults if the admin has never saved any. */
    @Transactional(readOnly = true)
    public SiteSettings current() {
        return repository.findById(SiteSettings.SINGLETON_ID).orElseGet(SiteSettings::new);
    }

    @Transactional
    public SiteSettings save(AppearanceForm form) {
        SiteSettings settings = current();
        settings.setStoreName(form.getStoreName().trim());
        settings.setFooterText(form.getFooterText().trim());
        settings.setAccentColor(form.getAccentColor().toLowerCase());
        settings.setNavbarColor(form.getNavbarColor().toLowerCase());
        settings.setBackgroundColor(form.getBackgroundColor().toLowerCase());
        settings.setFont(form.getFont());
        return repository.save(settings);
    }

    /** Puts everything back to the original look. */
    @Transactional
    public void reset() {
        repository.deleteById(SiteSettings.SINGLETON_ID);
    }
}
