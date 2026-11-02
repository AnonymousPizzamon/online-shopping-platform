package edu.utsa.cs3773.shoppingwebappteam9.cart;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.OrderItem;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** A shopper picks a Color on the product page and the choice follows the item to the admin's order details. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ItemOptionsFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void chosenColorFollowsTheItemToTheOrder() throws Exception {
        mockMvc.perform(multipart("/admin/listings").with(csrf()).with(user("admin").roles("USER", "ADMIN"))
                        .param("name", "Knit Beanie").param("description", "Warm hat.")
                        .param("price", "15.00").param("quantity", "3").param("active", "true")
                        .param("fieldNames", "Color", "Material")
                        .param("fieldValues", "Red, Blue", "Wool"))
                .andExpect(redirectedUrl("/admin/listings"));
        Item beanie = itemRepository.findAll().stream()
                .filter(i -> i.getName().equals("Knit Beanie")).findFirst().orElseThrow();
        String id = beanie.getId().toString();

        // Home sends shoppers to the product page to choose; the product page offers the colors.
        mockMvc.perform(get("/").with(shopper()))
                .andExpect(content().string(containsString("Choose options")));
        mockMvc.perform(get("/products/" + id).with(shopper()))
                .andExpect(content().string(containsString("name=\"opt:Color\" value=\"Red\"")))
                .andExpect(content().string(containsString("name=\"opt:Color\" value=\"Blue\"")))
                // A single-value field is information, not a choice.
                .andExpect(content().string(not(containsString("name=\"opt:Material\""))))
                .andExpect(content().string(containsString("Wool")));

        MockHttpSession cart = new MockHttpSession();
        // No color, or one that isn't offered: back to the product page with a message.
        mockMvc.perform(post("/cart/add").session(cart).with(csrf()).with(shopper()).param("itemId", id))
                .andExpect(redirectedUrl("/products/" + id))
                .andExpect(flash().attribute("optionError", "Please choose a Color."));
        mockMvc.perform(post("/cart/add").session(cart).with(csrf()).with(shopper())
                        .param("itemId", id).param("opt:Color", "Green"))
                .andExpect(flash().attribute("optionError", "\"Green\" isn't one of the Color options."));

        // Red and Blue are separate lines; together they can't exceed the 3 in stock.
        mockMvc.perform(post("/cart/add").session(cart).with(csrf()).with(shopper())
                        .param("itemId", id).param("opt:Color", "Red").param("quantity", "2"))
                .andExpect(redirectedUrl("/cart"));
        mockMvc.perform(post("/cart/add").session(cart).with(csrf()).with(shopper())
                        .param("itemId", id).param("opt:Color", "Blue").param("quantity", "2"))
                .andExpect(redirectedUrl("/cart"));
        mockMvc.perform(get("/cart").session(cart).with(shopper()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Color: Red")))
                .andExpect(content().string(containsString("Color: Blue")))
                .andExpect(content().string(containsString("value=\"" + id + "|Color: Blue\"")));

        // Removing the Blue line leaves Red alone.
        mockMvc.perform(post("/cart/remove").session(cart).with(csrf()).with(shopper())
                        .param("line", id + "|Color: Blue"))
                .andExpect(redirectedUrl("/cart"));
        mockMvc.perform(get("/checkout").session(cart).with(shopper()))
                .andExpect(content().string(containsString("Color: Red")))
                .andExpect(content().string(not(containsString("Color: Blue"))));

        mockMvc.perform(post("/checkout/place-order").session(cart).with(csrf()).with(shopper())
                        .param("fullName", "Sam Shopper").param("street", "1 UTSA Circle")
                        .param("city", "San Antonio").param("state", "TX").param("zip", "78249"))
                .andExpect(redirectedUrlPattern("/orders/*"));

        Order order = orderRepository.findAll(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "placedAt")).get(0);
        Order detailed = orderRepository.findDetailedById(order.getId()).orElseThrow();
        assertThat(detailed.getItems()).extracting(OrderItem::getOptions).containsExactly("Color: Red");
        assertThat(detailed.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(itemRepository.findById(beanie.getId()).orElseThrow().getAvailableQuantity()).isEqualTo(1);

        mockMvc.perform(get("/orders/" + order.getId()).with(shopper()))
                .andExpect(content().string(containsString("Color: Red")));
        mockMvc.perform(get("/admin/orders/" + order.getId()).with(user("admin").roles("USER", "ADMIN")))
                .andExpect(content().string(containsString("Color: Red")));
    }

    private static RequestPostProcessor shopper() {
        return user("shopper");
    }
}
