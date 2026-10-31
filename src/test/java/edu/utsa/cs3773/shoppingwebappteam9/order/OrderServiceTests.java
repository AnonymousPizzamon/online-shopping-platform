package edu.utsa.cs3773.shoppingwebappteam9.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemNotFoundException;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCodeRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.OrderItem;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import edu.utsa.cs3773.shoppingwebappteam9.domain.UserRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;

/**
 * placeOrder and the confirmation page against real Postgres.
 *
 * <p>Each test makes its own items rather than using the seeded catalog: the
 * Spring context (and its database) is shared with the other integration
 * tests, which assert on the seeded quantities.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderServiceTests {

    @Autowired private OrderService orderService;
    @Autowired private OrderRepository orderRepository;
    @Autowired private ItemRepository itemRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private DiscountCodeRepository discountCodeRepository;
    @Autowired private MockMvc mockMvc;

    @Test
    void placesTheOrderAndTakesTheStock() {
        Item mug = newItem("10.00", null, 5);
        Item lamp = newItem("20.00", "15.00", 3);

        Order order = orderService.placeOrder(cart(mug, 2, lamp, 1), shopper(), null);

        Order stored = orderRepository.findDetailedById(order.getId()).orElseThrow();
        assertThat(stored.getItems()).extracting(OrderItem::getQuantity).containsExactly(2, 1);
        assertThat(stored.getItems()).extracting(OrderItem::getUnitPrice)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("10.00"), new BigDecimal("15.00")); // sale price, not regular
        assertThat(stored.getSubtotal()).isEqualByComparingTo("35.00");
        assertThat(stored.getDiscountAmount()).isEqualByComparingTo("0.00");
        assertThat(stored.getTotal()).isEqualByComparingTo("37.89"); // 35.00 + 2.8875 → 2.89
        assertThat(stored.getTax()).isEqualByComparingTo("2.89");
        assertThat(stored.getOrderNumber()).startsWith("T9-");

        assertThat(quantityOf(mug)).isEqualTo(3);
        assertThat(quantityOf(lamp)).isEqualTo(2);
    }

    @Test
    void storesTheDiscountAmount() {
        Item item = newItem("50.00", null, 1);

        Order order = orderService.placeOrder(cart(item, 1), shopper(),
                discountCodeRepository.findByCodeIgnoreCase("team9").orElseThrow());

        assertThat(order.getDiscountAmount()).isEqualByComparingTo("5.00");
        assertThat(order.getTotal()).isEqualByComparingTo("48.71"); // 45.00 + 3.7125 → 3.71
    }

    @Test
    void writesNothingWhenOneLineIsShort() {
        Item plenty = newItem("10.00", null, 10);
        Item scarce = newItem("10.00", null, 1);
        long ordersBefore = orderRepository.count();

        assertThatThrownBy(() -> orderService.placeOrder(cart(plenty, 4, scarce, 2), shopper(), null))
                .isInstanceOfSatisfying(InsufficientStockException.class, e -> {
                    assertThat(e.getItemId()).isEqualTo(scarce.getId());
                    assertThat(e.getItemName()).isEqualTo(scarce.getName());
                    assertThat(e.getRequested()).isEqualTo(2);
                    assertThat(e.getAvailable()).isEqualTo(1);
                });

        assertThat(orderRepository.count()).isEqualTo(ordersBefore);
        assertThat(quantityOf(plenty)).isEqualTo(10);
        assertThat(quantityOf(scarce)).isEqualTo(1);
    }

    @Test
    void canSellTheLastUnitButNotOneMore() {
        Item item = newItem("10.00", null, 2);

        orderService.placeOrder(cart(item, 2), shopper(), null);

        assertThat(quantityOf(item)).isZero();
        assertThatThrownBy(() -> orderService.placeOrder(cart(item, 1), shopper(), null))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(quantityOf(item)).isZero();
    }

    @Test
    void treatsADeactivatedItemAsOutOfStock() {
        Item item = newItem("10.00", null, 5);
        item.setActive(false);
        itemRepository.save(item);

        assertThatThrownBy(() -> orderService.placeOrder(cart(item, 1), shopper(), null))
                .isInstanceOfSatisfying(InsufficientStockException.class,
                        e -> assertThat(e.getAvailable()).isZero());
    }

    @Test
    void rejectsBadCarts() {
        Item item = newItem("10.00", null, 5);

        assertThatThrownBy(() -> orderService.placeOrder(Map.of(), shopper(), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> orderService.placeOrder(cart(item, 0), shopper(), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> orderService.placeOrder(cart(item, -1), shopper(), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> orderService.placeOrder(Map.of(999_999L, 1), shopper(), null))
                .isInstanceOf(ItemNotFoundException.class);
        assertThat(quantityOf(item)).isEqualTo(5);
    }

    @Test
    void historySortsByDateCustomerAndTotal() {
        // A7's three sorts, by the property names the Order javadoc gives.
        assertThat(orderRepository.findAll(Sort.by("placedAt"))).isNotEmpty();
        // Outside any transaction, as a controller would be: the customer must
        // already be loaded, or reading its name throws.
        assertThat(orderRepository.findAll(Sort.by("customer.name")))
                .extracting(o -> o.getCustomer().getName())
                .isSortedAccordingTo(String::compareTo);
        assertThat(orderRepository.findAll(Sort.by(Sort.Direction.DESC, "total")))
                .extracting(Order::getTotal)
                .isSortedAccordingTo((a, b) -> b.compareTo(a));
    }

    @Test
    void confirmationPageShowsTheOrderToItsCustomer() throws Exception {
        Item item = newItem("12.50", null, 5);
        Order order = orderService.placeOrder(cart(item, 2), shopper(), null);

        mockMvc.perform(get("/orders/" + order.getId()).with(user("shopper").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(order.getOrderNumber())))
                .andExpect(content().string(Matchers.containsString(item.getName())))
                .andExpect(content().string(Matchers.containsString("$27.06"))); // 25.00 + 2.0625 → 2.06
    }

    @Test
    void confirmationPageHidesOtherCustomersOrders() throws Exception {
        Item item = newItem("10.00", null, 5);
        Order order = orderService.placeOrder(cart(item, 1), shopper(), null);

        mockMvc.perform(get("/orders/" + order.getId()).with(user("taylor").roles("USER")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/orders/" + order.getId()).with(user("admin").roles("USER", "ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void confirmationPageRequiresSignIn() throws Exception {
        mockMvc.perform(get("/orders/1"))
                .andExpect(status().is3xxRedirection());
    }

    private User shopper() {
        return userRepository.findByUsername("shopper").orElseThrow();
    }

    private Item newItem(String price, String salePrice, int quantity) {
        return itemRepository.save(new Item("Test item " + UUID.randomUUID(), "For OrderServiceTests",
                new BigDecimal(price), salePrice == null ? null : new BigDecimal(salePrice),
                quantity, "product-placeholder.svg"));
    }

    private int quantityOf(Item item) {
        return itemRepository.findById(item.getId()).orElseThrow().getAvailableQuantity();
    }

    private static Map<Long, Integer> cart(Item item, int quantity) {
        Map<Long, Integer> cart = new LinkedHashMap<>();
        cart.put(item.getId(), quantity);
        return cart;
    }

    private static Map<Long, Integer> cart(Item first, int firstQuantity, Item second, int secondQuantity) {
        Map<Long, Integer> cart = cart(first, firstQuantity);
        cart.put(second.getId(), secondQuantity);
        return cart;
    }
}
