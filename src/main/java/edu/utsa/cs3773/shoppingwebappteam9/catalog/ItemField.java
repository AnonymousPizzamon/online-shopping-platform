package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Arrays;
import java.util.List;

/**
 * One custom field the admin added to a listing, such as "Color: Red, Blue"
 * or "Material: Cotton". Values are kept as the comma-separated text the
 * admin typed and split for display.
 */
@Embeddable
public class ItemField {

    public static final int MAX_NAME_LENGTH = 40;
    public static final int MAX_VALUES_LENGTH = 500;

    @Column(name = "field_name", length = MAX_NAME_LENGTH, nullable = false)
    private String name;

    @Column(name = "field_values", length = MAX_VALUES_LENGTH, nullable = false)
    private String valuesText;

    protected ItemField() {
    }

    public ItemField(String name, List<String> values) {
        this.name = name;
        this.valuesText = String.join(", ", values);
    }

    public String getName() { return name; }

    /** The values as typed, comma-separated, for editing. */
    public String getValuesText() { return valuesText; }

    public List<String> getValues() {
        return splitValues(valuesText);
    }

    /** Splits "Red, Blue,, Green " into [Red, Blue, Green]: trimmed, blanks and repeats dropped. */
    public static List<String> splitValues(String text) {
        if (text == null) {
            return List.of();
        }
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .distinct()
                .toList();
    }
}
