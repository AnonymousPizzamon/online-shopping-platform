package edu.utsa.cs3773.shoppingwebappteam9.order;

import java.util.List;
import java.util.Optional;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Orders, for this package and for Figgy's admin screens (A6, A7).
 *
 * <p>For A7's three sorts, use {@code findAll(Sort.by(...))} with
 * {@code "placedAt"}, {@code "customer.name"} or {@code "total"}.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Every order with its customer loaded, so a list page can show
     * {@code order.customer.name} — open-in-view is off, and without this the
     * template fails on the lazy customer.
     */
    @Override
    @EntityGraph(attributePaths = {"customer"})
    List<Order> findAll(Sort sort);

    /**
     * Loads the order with its customer, lines and items in one query.
     * open-in-view is off, so a page that walks those associations needs this
     * rather than {@code findById}.
     */
    @EntityGraph(attributePaths = {"customer", "items", "items.item"})
    Optional<Order> findDetailedById(Long id);
}
