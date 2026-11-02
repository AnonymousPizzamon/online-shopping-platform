package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemField;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** What the My Listings create/edit form submits. Limits match {@link Item}'s columns. */
public class ListingForm {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must be 120 characters or fewer")
    private String name;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must be 1000 characters or fewer")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    @DecimalMin(value = "0.01", message = "Sale price must be greater than 0")
    private BigDecimal salePrice;

    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer quantity;

    private boolean active = true;

    // Custom fields, as two parallel lists: fieldNames[i] goes with fieldValues[i]
    // (comma-separated). Rows left completely blank are ignored.
    private List<String> fieldNames = new ArrayList<>();
    private List<String> fieldValues = new ArrayList<>();

    private List<MultipartFile> images = new ArrayList<>();

    // Current photos the admin ticked "Remove" on (edit form only).
    private List<String> removePhotos = new ArrayList<>();

    /** Pre-fills the edit form from an existing item. */
    public static ListingForm from(Item item) {
        ListingForm form = new ListingForm();
        form.setName(item.getName());
        form.setDescription(item.getDescription());
        form.setPrice(item.getPrice());
        form.setSalePrice(item.getSalePrice());
        form.setQuantity(item.getAvailableQuantity());
        form.setActive(item.isActive());
        for (ItemField field : item.getFields()) {
            form.getFieldNames().add(field.getName());
            form.getFieldValues().add(field.getValuesText());
        }
        return form;
    }

    /** Most custom fields one listing can have. */
    static final int MAX_FIELDS = 20;

    /** The filled-in rows as fields. Call {@link #fieldProblem()} first; this assumes it returned null. */
    public List<ItemField> cleanedFields() {
        List<ItemField> fields = new ArrayList<>();
        for (int i = 0; i < rowCount(); i++) {
            String name = at(fieldNames, i);
            List<String> values = ItemField.splitValues(at(fieldValues, i));
            if (!name.isEmpty() || !values.isEmpty()) {
                fields.add(new ItemField(name, values));
            }
        }
        return fields;
    }

    /** Null when the custom fields are fine, otherwise the message to show. */
    public String fieldProblem() {
        List<String> seen = new ArrayList<>();
        int filled = 0;
        for (int i = 0; i < rowCount(); i++) {
            String name = at(fieldNames, i);
            List<String> values = ItemField.splitValues(at(fieldValues, i));
            if (name.isEmpty() && values.isEmpty()) {
                continue;
            }
            filled++;
            if (name.isEmpty()) {
                return "Every field needs a name (values \"" + String.join(", ", values) + "\" have none).";
            }
            if (values.isEmpty()) {
                return "Field \"" + name + "\" needs at least one value.";
            }
            if (name.length() > ItemField.MAX_NAME_LENGTH) {
                return "Field names must be " + ItemField.MAX_NAME_LENGTH + " characters or fewer.";
            }
            if (String.join(", ", values).length() > ItemField.MAX_VALUES_LENGTH) {
                return "The values for \"" + name + "\" are too long.";
            }
            if (seen.contains(name.toLowerCase())) {
                return "There are two fields called \"" + name + "\".";
            }
            seen.add(name.toLowerCase());
        }
        if (filled > MAX_FIELDS) {
            return "A listing can have at most " + MAX_FIELDS + " fields.";
        }
        return null;
    }

    private int rowCount() {
        return Math.max(fieldNames == null ? 0 : fieldNames.size(), fieldValues == null ? 0 : fieldValues.size());
    }

    private static String at(List<String> list, int i) {
        return list == null || i >= list.size() || list.get(i) == null ? "" : list.get(i).trim();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<String> getFieldNames() { return fieldNames; }
    public void setFieldNames(List<String> fieldNames) { this.fieldNames = fieldNames; }
    public List<String> getFieldValues() { return fieldValues; }
    public void setFieldValues(List<String> fieldValues) { this.fieldValues = fieldValues; }
    public List<MultipartFile> getImages() { return images; }
    public void setImages(List<MultipartFile> images) { this.images = images; }
    public List<String> getRemovePhotos() { return removePhotos; }
    public void setRemovePhotos(List<String> removePhotos) { this.removePhotos = removePhotos; }
}
