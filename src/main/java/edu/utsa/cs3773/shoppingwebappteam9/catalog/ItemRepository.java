package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Database access for products; public catalog queries always exclude inactive records. */
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByActiveTrue();
    // Spring Data derives: (active AND name matches) OR (active AND description matches).
    List<Item> findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndDescriptionContainingIgnoreCase(
            String name, String description);
    Optional<Item> findByIdAndActiveTrue(Long id);
}
