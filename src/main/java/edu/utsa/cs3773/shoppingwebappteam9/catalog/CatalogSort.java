package edu.utsa.cs3773.shoppingwebappteam9.catalog;

/** Sort values accepted by the catalog's {@code sort} query parameter. */
public enum CatalogSort {
    NAME,
    PRICE_ASC,
    PRICE_DESC,
    AVAILABILITY;

    public static CatalogSort fromRequest(String value) {
        if (value == null || value.isBlank()) {
            return NAME;
        }
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            // Treat stale or hand-edited URLs as the default instead of returning an error page.
            return NAME;
        }
    }
}
