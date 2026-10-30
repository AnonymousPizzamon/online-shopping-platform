package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Owns catalog queries and item business rules. Controllers use this layer so
 * R3 cart code and R4 admin code can share pricing and inventory behavior.
 */
@Service
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<Item> search(String query, CatalogSort sort) {
        String normalizedQuery = query == null ? "" : query.trim();
        List<Item> items = normalizedQuery.isEmpty()
                ? itemRepository.findByActiveTrue()
                : itemRepository.findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndDescriptionContainingIgnoreCase(
                        normalizedQuery, normalizedQuery);
        // Effective-price sorting accounts for sales, not just the regular price column.
        return items.stream().sorted(comparatorFor(sort)).toList();
    }

    public Item getActive(long id) {
        return itemRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ItemNotFoundException(id));
    }

    public Item getForAdministration(long id) {
        return itemRepository.findById(id).orElseThrow(() -> new ItemNotFoundException(id));
    }

    /**
     * Shared cart/checkout boundary for validating inventory. Returning the
     * item lets callers use the same effective price after the stock check.
     */
    public Item requireAvailableQuantity(long id, int requestedQuantity) {
        if (requestedQuantity < 1) {
            throw new IllegalArgumentException("Requested quantity must be at least 1.");
        }
        Item item = getActive(id);
        if (requestedQuantity > item.getAvailableQuantity()) {
            throw new InsufficientStockException(item, requestedQuantity);
        }
        return item;
    }

    @Transactional
    public Item save(Item item) {
        validateSalePrice(item);
        return itemRepository.save(item);
    }

    @Transactional
    public void deactivate(long id) {
        // Soft deletion preserves items referenced by historical order lines.
        Item item = getForAdministration(id);
        item.setActive(false);
    }

    private Comparator<Item> comparatorFor(CatalogSort sort) {
        return switch (sort) {
            case PRICE_ASC -> Comparator.comparing(Item::getEffectivePrice).thenComparing(Item::getName);
            case PRICE_DESC -> Comparator.comparing(Item::getEffectivePrice).reversed().thenComparing(Item::getName);
            case AVAILABILITY -> Comparator.comparing(Item::isAvailable).reversed()
                    .thenComparing(Comparator.comparingInt(Item::getAvailableQuantity).reversed())
                    .thenComparing(Item::getName);
            case NAME -> Comparator.comparing(Item::getName, String.CASE_INSENSITIVE_ORDER);
        };
    }

    private void validateSalePrice(Item item) {
        if (item.getSalePrice() != null && item.getPrice() != null
                && item.getSalePrice().compareTo(item.getPrice()) > 0) {
            throw new IllegalArgumentException("Sale price cannot exceed the regular price.");
        }
    }
}
