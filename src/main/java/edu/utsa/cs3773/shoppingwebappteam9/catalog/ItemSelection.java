package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Checks the options a shopper picked on a product page ("Color" → "Red")
 * against the item's custom fields and turns them into the text stored on
 * the cart line and the order, e.g. "Color: Red · Size: M".
 *
 * <p>Only fields with more than one value are choices; a field with a single
 * value ("Material: Cotton") is just information and is never asked for.
 */
public final class ItemSelection {

    /** Separates choices in the stored text. */
    public static final String SEPARATOR = " · ";

    private ItemSelection() {
    }

    /** Thrown when a choice is missing or isn't one of the field's values. */
    public static class InvalidSelectionException extends RuntimeException {
        public InvalidSelectionException(String message) {
            super(message);
        }
    }

    /**
     * @param chosen field name → picked value; extra entries are ignored
     * @return the selection text, or "" when the item has no choices
     * @throws InvalidSelectionException naming the first field that wasn't picked properly
     */
    public static String describe(Item item, Map<String, String> chosen) {
        List<String> parts = new ArrayList<>();
        for (ItemField field : item.getChoiceFields()) {
            String value = chosen.get(field.getName());
            if (value == null || value.isBlank()) {
                throw new InvalidSelectionException("Please choose a " + field.getName() + ".");
            }
            if (!field.getValues().contains(value.trim())) {
                throw new InvalidSelectionException("\"" + value.trim() + "\" isn't one of the "
                        + field.getName() + " options.");
            }
            parts.add(field.getName() + ": " + value.trim());
        }
        return String.join(SEPARATOR, parts);
    }
}
