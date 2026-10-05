package edu.utsa.cs3773.shoppingwebappteam9.order;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCodeRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import edu.utsa.cs3773.shoppingwebappteam9.domain.UserRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * A few past orders from different customers on different days, so the admin
 * order screens (A6, A7) have something to show and sort before anyone has
 * checked out.
 *
 * <p>Runs on {@code ApplicationReadyEvent} rather than as a
 * {@code CommandLineRunner} because it needs the catalog seed to have run
 * first. Users and discount codes come from {@code data.sql}. Only runs when
 * the orders table is empty, and does not take stock: these stand in for
 * orders that happened before the current quantities were counted.
 */
@Component
public class DemoOrderSeedData {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final DiscountCodeRepository discountCodeRepository;

    public DemoOrderSeedData(OrderRepository orderRepository, UserRepository userRepository,
                             ItemRepository itemRepository, DiscountCodeRepository discountCodeRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.discountCodeRepository = discountCodeRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        if (orderRepository.count() != 0) {
            return;
        }
        List<Item> items = itemRepository.findAll(Sort.by("id"));
        User shopper = userRepository.findByUsername("shopper").orElse(null);
        User taylor = userRepository.findByUsername("taylor").orElse(null);
        User jordan = userRepository.findByUsername("jordan").orElse(null);
        if (items.size() < 4 || shopper == null || taylor == null || jordan == null) {
            return;
        }
        Instant now = Instant.now();

        Order first = new Order(taylor, now.minus(Duration.ofDays(9)));
        first.addItem(items.get(1), 3, items.get(1).getEffectivePrice());
        first.addItem(items.get(0), 1, items.get(0).getEffectivePrice());
        price(first, null);

        Order second = new Order(shopper, now.minus(Duration.ofDays(4)));
        second.addItem(items.get(2), 1, items.get(2).getEffectivePrice());
        price(second, "TEAM9");

        Order third = new Order(jordan, now.minus(Duration.ofDays(2)));
        third.addItem(items.get(3), 2, items.get(3).getEffectivePrice());
        third.addItem(items.get(1), 1, items.get(1).getEffectivePrice());
        price(third, null);

        Order fourth = new Order(taylor, now.minus(Duration.ofHours(5)));
        fourth.addItem(items.get(0), 4, items.get(0).getEffectivePrice());
        price(fourth, "SAVE20");

        orderRepository.saveAll(List.of(first, second, third, fourth));
    }

    private void price(Order order, String code) {
        OrderTotals totals = OrderTotals.of(order.getSubtotal(),
                code == null ? null : discountCodeRepository.findByCodeIgnoreCase(code).orElse(null));
        order.setAmounts(totals.discountAmount(), totals.total());
    }
}
