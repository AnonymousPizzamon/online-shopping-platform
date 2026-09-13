package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Supplies a usable demonstration catalog only when the items table is empty. */
@Configuration
public class CatalogSeedData {

    @Bean
    CommandLineRunner seedCatalog(ItemRepository itemRepository) {
        return args -> {
            // Never overwrite or duplicate products created by an administrator.
            if (itemRepository.count() != 0) {
                return;
            }
            itemRepository.saveAll(List.of(
                    new Item("Coffee Mug", "Stoneware mug for coffee or tea.",
                            new BigDecimal("12.99"), new BigDecimal("9.99"), 40, "product-placeholder.svg"),
                    new Item("Spiral Notebook", "College-ruled notebook with 100 pages.",
                            new BigDecimal("4.50"), null, 0, "product-placeholder.svg"),
                    new Item("Canvas Backpack", "Everyday backpack with a padded laptop sleeve.",
                            new BigDecimal("34.95"), null, 12, "product-placeholder.svg"),
                    new Item("Desk Lamp", "Adjustable LED lamp with three brightness levels.",
                            new BigDecimal("27.00"), new BigDecimal("22.50"), 5, "product-placeholder.svg")
            ));
        };
    }
}
