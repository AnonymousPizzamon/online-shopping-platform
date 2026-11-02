package edu.utsa.cs3773.shoppingwebappteam9.admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * The store's name and look, edited on the admin's Site appearance page and
 * applied to every page by fragments/layout.html. There is only ever one row
 * ({@link #SINGLETON_ID}); until the admin saves, the defaults below are used,
 * which match the original Team 9 Shop look.
 */
@Entity
@Table(name = "site_settings")
public class SiteSettings {

    static final long SINGLETON_ID = 1L;

    public static final String DEFAULT_STORE_NAME = "Team 9 Shop";
    public static final String DEFAULT_FOOTER_TEXT = "CS 3773 · Team 9";
    public static final String DEFAULT_ACCENT_COLOR = "#0d6efd";
    public static final String DEFAULT_NAVBAR_COLOR = "#ffffff";
    public static final String DEFAULT_BACKGROUND_COLOR = "#f8f9fa";

    /** The font choices offered, each with the CSS font stack it applies. */
    public enum Font {
        SYSTEM("System default", "system-ui, -apple-system, \"Segoe UI\", Roboto, \"Helvetica Neue\", Arial, sans-serif"),
        SERIF("Classic serif", "Georgia, Cambria, \"Times New Roman\", Times, serif"),
        ROUNDED("Rounded", "ui-rounded, \"SF Pro Rounded\", \"Arial Rounded MT Bold\", \"Trebuchet MS\", sans-serif"),
        MONOSPACE("Typewriter", "ui-monospace, SFMono-Regular, Menlo, Consolas, \"Courier New\", monospace");

        private final String label;
        private final String stack;

        Font(String label, String stack) {
            this.label = label;
            this.stack = stack;
        }

        public String getLabel() { return label; }
        public String getStack() { return stack; }
    }

    @Id
    private Long id = SINGLETON_ID;

    @Column(length = 60, nullable = false)
    private String storeName = DEFAULT_STORE_NAME;

    @Column(length = 120, nullable = false)
    private String footerText = DEFAULT_FOOTER_TEXT;

    @Column(length = 7, nullable = false)
    private String accentColor = DEFAULT_ACCENT_COLOR;

    @Column(length = 7, nullable = false)
    private String navbarColor = DEFAULT_NAVBAR_COLOR;

    @Column(length = 7, nullable = false)
    private String backgroundColor = DEFAULT_BACKGROUND_COLOR;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Font font = Font.SYSTEM;

    public Long getId() { return id; }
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
    public Font getFont() { return font; }
    public void setFont(Font font) { this.font = font; }

    // --- Derived values the layout uses so text stays readable on any color ---

    /** Bootstrap's own theme for the page: dark when the background is dark. */
    public String getPageTheme() { return isDark(backgroundColor) ? "dark" : "light"; }

    /** Theme for the navbar and footer, chosen from their background color. */
    public String getNavbarTheme() { return isDark(navbarColor) ? "dark" : "light"; }

    /** Text color to put on accent-colored buttons and badges. */
    public String getAccentTextColor() { return isDark(accentColor) ? "#ffffff" : "#000000"; }

    /** The accent as "r, g, b", which Bootstrap's --bs-primary-rgb expects. */
    public String getAccentRgb() {
        int[] rgb = rgb(accentColor);
        return rgb[0] + ", " + rgb[1] + ", " + rgb[2];
    }

    /** The accent darkened a little, for hover and pressed button states. */
    public String getAccentHoverColor() {
        int[] rgb = rgb(accentColor);
        return "#%02x%02x%02x".formatted((int) (rgb[0] * 0.85), (int) (rgb[1] * 0.85), (int) (rgb[2] * 0.85));
    }

    /** WCAG relative luminance below the midpoint between black and white text contrast. */
    static boolean isDark(String hex) {
        int[] rgb = rgb(hex);
        double luminance = 0.2126 * linear(rgb[0]) + 0.7152 * linear(rgb[1]) + 0.0722 * linear(rgb[2]);
        return luminance < 0.179;
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int[] rgb(String hex) {
        int value = Integer.parseInt(hex.substring(1), 16);
        return new int[]{(value >> 16) & 0xff, (value >> 8) & 0xff, value & 0xff};
    }
}
