package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/** Fast unit coverage for R2 rules; unlike integration tests, these do not require Docker. */
class ItemServiceTests {

    @Test
    void searchesNamesAndDescriptionsCaseInsensitively() {
        Item mug = item("Mug", "Coffee cup", "12.99", null, 3);
        ItemService itemService = serviceWith(Map.of(
                "findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndDescriptionContainingIgnoreCase",
                List.of(mug)));

        assertThat(itemService.search(" coffee ", CatalogSort.NAME)).containsExactly(mug);
    }

    @Test
    void sortsByEffectiveSalePrice() {
        Item regular = item("Regular", "Description", "10.00", null, 2);
        Item sale = item("Sale", "Description", "20.00", "8.00", 2);
        ItemService itemService = serviceWith(Map.of("findByActiveTrue", List.of(regular, sale)));

        assertThat(itemService.search("", CatalogSort.PRICE_ASC)).containsExactly(sale, regular);
    }

    @Test
    void sortsAvailableItemsBeforeOutOfStockItems() {
        Item unavailable = item("Unavailable", "Description", "5.00", null, 0);
        Item available = item("Available", "Description", "5.00", null, 2);
        ItemService itemService = serviceWith(Map.of("findByActiveTrue", List.of(unavailable, available)));

        assertThat(itemService.search("", CatalogSort.AVAILABILITY)).containsExactly(available, unavailable);
    }

    @Test
    void rejectsSalePriceAboveRegularPrice() {
        Item item = item("Mug", "Description", "10.00", "11.00", 1);
        ItemService itemService = serviceWith(Map.of());

        assertThatThrownBy(() -> itemService.save(item))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sale price");
    }

    @Test
    void deactivateHidesItemWithoutDeletingIt() {
        Item item = item("Mug", "Description", "10.00", null, 1);
        ItemService itemService = serviceWith(Map.of("findById", Optional.of(item)));

        itemService.deactivate(7L);

        assertThat(item.isActive()).isFalse();
    }

    @Test
    void acceptsQuantityWithinAvailableStock() {
        Item item = item("Mug", "Description", "10.00", null, 3);
        ItemService itemService = serviceWith(Map.of("findByIdAndActiveTrue", Optional.of(item)));

        assertThat(itemService.requireAvailableQuantity(7L, 2)).isSameAs(item);
    }

    @Test
    void rejectsZeroOrNegativeRequestedQuantity() {
        ItemService itemService = serviceWith(Map.of());

        assertThatThrownBy(() -> itemService.requireAvailableQuantity(7L, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least 1");
    }

    @Test
    void rejectsRequestedQuantityAboveAvailableStock() {
        Item item = item("Mug", "Description", "10.00", null, 3);
        ItemService itemService = serviceWith(Map.of("findByIdAndActiveTrue", Optional.of(item)));

        assertThatThrownBy(() -> itemService.requireAvailableQuantity(7L, 4))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("3 available");
    }

    private ItemService serviceWith(Map<String, Object> responses) {
        // A small proxy keeps these tests compatible with JDKs where Mockito cannot self-attach.
        Map<String, Object> mutableResponses = new HashMap<>(responses);
        ItemRepository repository = (ItemRepository) Proxy.newProxyInstance(
                ItemRepository.class.getClassLoader(),
                new Class<?>[]{ItemRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("save")) {
                        return args[0];
                    }
                    if (mutableResponses.containsKey(method.getName())) {
                        return mutableResponses.get(method.getName());
                    }
                    throw new UnsupportedOperationException("Unexpected repository call: " + method.getName());
                });
        return new ItemService(repository);
    }

    private Item item(String name, String description, String price, String salePrice, int quantity) {
        return new Item(name, description, new BigDecimal(price),
                salePrice == null ? null : new BigDecimal(salePrice), quantity, "product-placeholder.svg");
    }
}
