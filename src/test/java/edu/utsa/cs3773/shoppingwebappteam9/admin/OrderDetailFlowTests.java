package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderDetailFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Test
    void checkoutAddressShowsOnTheAdminOrderDetails() throws Exception {
        // Own item: tests share one DB, so ordering a seeded item changes stock other tests check.
        Item item = itemRepository.save(new Item("Order detail item " + UUID.randomUUID(),
                "For OrderDetailFlowTests", new BigDecimal("8.00"), null, 5, "product-placeholder.svg"));

        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/cart/add").session(session).with(csrf()).with(user("taylor"))
                .param("itemId", item.getId().toString()).param("quantity", "2"));

        // A missing address part is refused and the form keeps what was typed.
        mockMvc.perform(post("/checkout/place-order").session(session).with(csrf()).with(user("taylor"))
                        .param("fullName", "Taylor Nguyen").param("street", "742 Evergreen Terrace")
                        .param("city", "Springfield").param("state", "").param("zip", "62704"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Please fill in every part of the shipping address.")))
                .andExpect(content().string(containsString("value=\"742 Evergreen Terrace\"")));

        mockMvc.perform(post("/checkout/place-order").session(session).with(csrf()).with(user("taylor"))
                        .param("fullName", " Taylor Nguyen ").param("street", "742 Evergreen Terrace")
                        .param("city", "Springfield").param("state", "IL").param("zip", "62704"))
                .andExpect(redirectedUrlPattern("/orders/*"));

        Order order = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "placedAt")).get(0);
        assertThat(order.getShippingAddress().getFullName()).isEqualTo("Taylor Nguyen");

        // The Orders list links to it.
        mockMvc.perform(get("/admin/orders").with(admin()))
                .andExpect(content().string(containsString("/admin/orders/" + order.getId() + "?sort=NEWEST")));

        mockMvc.perform(get("/admin/orders/" + order.getId()).with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(order.getOrderNumber())))
                .andExpect(content().string(containsString("742 Evergreen Terrace")))
                .andExpect(content().string(containsString("Springfield, IL 62704")))
                .andExpect(content().string(containsString("Taylor Nguyen")))
                .andExpect(content().string(containsString(item.getName())))
                .andExpect(content().string(containsString("Mark as complete")));

        // Completing from the details page stays on it.
        mockMvc.perform(post("/admin/orders/" + order.getId() + "/complete").with(csrf()).with(admin())
                        .param("returnTo", "detail").param("sort", "NEWEST"))
                .andExpect(redirectedUrl("/admin/orders/" + order.getId() + "?sort=NEWEST"));
        mockMvc.perform(get("/admin/orders/" + order.getId()).with(admin()))
                .andExpect(content().string(containsString("Completed")))
                .andExpect(content().string(containsString("Move back to open")));
    }

    @Test
    void seededOrdersWithoutAnAddressStillOpen() throws Exception {
        Order oldest = orderRepository.findAll(Sort.by("placedAt")).get(0);
        mockMvc.perform(get("/admin/orders/" + oldest.getId()).with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No address on file")));
    }

    @Test
    void detailsAreAdminOnlyAndMissingOrdersAre404() throws Exception {
        mockMvc.perform(get("/admin/orders/999999").with(admin()))
                .andExpect(status().isNotFound());
        Order any = orderRepository.findAll().get(0);
        mockMvc.perform(get("/admin/orders/" + any.getId()).with(user("shopper")))
                .andExpect(status().isForbidden());
    }

    private static RequestPostProcessor admin() {
        return user("admin").roles("USER", "ADMIN");
    }
}
