package edu.utsa.cs3773.shoppingwebappteam9.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** What the Site appearance form submits. Colors are "#rrggbb", as an HTML color picker sends them. */
public class AppearanceForm {

    private static final String HEX = "^#[0-9a-fA-F]{6}$";
    private static final String HEX_MESSAGE = "Pick a color (format #rrggbb)";

    @NotBlank(message = "Store name is required")
    @Size(max = 60, message = "Store name must be 60 characters or fewer")
    private String storeName;

    @NotBlank(message = "Footer text is required")
    @Size(max = 120, message = "Footer text must be 120 characters or fewer")
    private String footerText;

    @NotNull(message = HEX_MESSAGE)
    @Pattern(regexp = HEX, message = HEX_MESSAGE)
    private String accentColor;

    @NotNull(message = HEX_MESSAGE)
    @Pattern(regexp = HEX, message = HEX_MESSAGE)
    private String navbarColor;

    @NotNull(message = HEX_MESSAGE)
    @Pattern(regexp = HEX, message = HEX_MESSAGE)
    private String backgroundColor;

    @NotNull(message = "Pick a font")
    private SiteSettings.Font font;

    public static AppearanceForm from(SiteSettings settings) {
        AppearanceForm form = new AppearanceForm();
        form.setStoreName(settings.getStoreName());
        form.setFooterText(settings.getFooterText());
        form.setAccentColor(settings.getAccentColor());
        form.setNavbarColor(settings.getNavbarColor());
        form.setBackgroundColor(settings.getBackgroundColor());
        form.setFont(settings.getFont());
        return form;
    }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public String getFooterText() { return footerText; }
    public void setFooterText(String footerText) { this.footerText = footerText; }
    public String getAccentColor() { return accentColor; }
    public void setAccentColor(String accentColor) { this.accentColor = accentColor; }
    public String getNavbarColor() { return navbarColor; }
    public void setNavbarColor(String navbarColor) { this.navbarColor = navbarColor; }
    public String getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(String backgroundColor) { this.backgroundColor = backgroundColor; }
    public SiteSettings.Font getFont() { return font; }
    public void setFont(SiteSettings.Font font) { this.font = font; }
}
