package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemField;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemRepository;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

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

/**
 * The admin lists an item through My Listings, a shopper buys it through the
 * normal cart and checkout, and the order shows on the admin's Orders page.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ListingFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void adminListingIsSoldThroughTheCart() throws Exception {
        MockMultipartFile front = new MockMultipartFile("images", "front.png", "image/png", new byte[]{1, 2, 3});
        MockMultipartFile back = new MockMultipartFile("images", "back.jpg", "image/jpeg", new byte[]{4, 5});
        mockMvc.perform(multipart("/admin/listings").file(front).file(back).with(csrf()).with(admin())
                        .param("name", "Handmade Lamp")
                        .param("description", "Walnut base, linen shade.")
                        .param("price", "25.00")
                        .param("quantity", "3")
                        .param("active", "true")
                        .param("fieldNames", "Color", "Material", "")
                        .param("fieldValues", "Red, Blue,, Red", "Walnut", ""))
                .andExpect(redirectedUrl("/admin/listings"));

        Item lamp = findByName("Handmade Lamp");
        assertThat(lamp.getPhotos()).hasSize(2);
        assertThat(lamp.getImageFile()).isEqualTo(lamp.getPhotos().get(0)).startsWith("uploads/").endsWith(".png");
        assertThat(lamp.getFields()).extracting(ItemField::getName).containsExactly("Color", "Material");
        assertThat(lamp.getFields().get(0).getValues()).containsExactly("Red", "Blue");

        // It is a normal catalog item: on the home page, with photos and fields on its page.
        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("Handmade Lamp")))
                .andExpect(content().string(containsString("/images/" + lamp.getImageFile())));
        mockMvc.perform(get("/products/" + lamp.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Blue")))
                .andExpect(content().string(containsString("Material:")))
                .andExpect(content().string(containsString("/images/" + lamp.getPhotos().get(1))));
        // The uploaded photo itself is served publicly.
        mockMvc.perform(get("/images/" + lamp.getImageFile()))
                .andExpect(status().isOk())
                .andExpect(content().bytes(new byte[]{1, 2, 3}));

        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/cart/add").session(session).with(csrf()).with(user("shopper"))
                        .param("itemId", lamp.getId().toString()).param("quantity", "2")
                        .param("opt:Color", "Red"))
                .andExpect(redirectedUrl("/cart"));
        mockMvc.perform(post("/checkout/place-order").session(session).with(csrf()).with(user("shopper"))
                        .param("fullName", "Sam Shopper").param("street", "1 UTSA Circle")
                        .param("city", "San Antonio").param("state", "TX").param("zip", "78249"))
                .andExpect(redirectedUrlPattern("/orders/*"));
        assertThat(findByName("Handmade Lamp").getAvailableQuantity()).isEqualTo(1);

        // New orders land in the Open tab.
        mockMvc.perform(get("/admin/orders").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Handmade Lamp")))
                .andExpect(content().string(containsString("Sam Shopper")))
                .andExpect(content().string(containsString("Mark as complete")));

        // The order just placed is the newest one (the seeded demo orders are all older).
        Order order = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "placedAt")).get(0);
        assertThat(order.getCustomer().getUsername()).isEqualTo("shopper");
        mockMvc.perform(post("/admin/orders/" + order.getId() + "/complete").with(csrf()).with(admin())
                        .param("sort", "OLDEST"))
                .andExpect(redirectedUrl("/admin/orders?status=open&sort=OLDEST"));
        assertThat(orderRepository.findById(order.getId()).orElseThrow().isOpen()).isFalse();

        mockMvc.perform(get("/admin/orders").with(admin()))
                .andExpect(content().string(not(containsString("Handmade Lamp"))));
        mockMvc.perform(get("/admin/orders").param("status", "completed").with(admin()))
                .andExpect(content().string(containsString("Handmade Lamp")))
                .andExpect(content().string(containsString("Move back to open")));

        mockMvc.perform(post("/admin/orders/" + order.getId() + "/reopen").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/orders?status=completed&sort=NEWEST"));
        Order reopened = orderRepository.findById(order.getId()).orElseThrow();
        assertThat(reopened.isOpen()).isTrue();
        assertThat(reopened.getCompletedAt()).isNull();
    }

    @Test
    void adminEditsListingPhotosFieldsAndVisibility() throws Exception {
        MockMultipartFile first = new MockMultipartFile("images", "a.png", "image/png", new byte[]{1});
        MockMultipartFile second = new MockMultipartFile("images", "b.png", "image/png", new byte[]{2});
        mockMvc.perform(multipart("/admin/listings").file(first).file(second).with(csrf()).with(admin())
                        .param("name", "Old Chair")
                        .param("description", "Sturdy.")
                        .param("price", "40.00")
                        .param("quantity", "2")
                        .param("active", "true")
                        .param("fieldNames", "Finish").param("fieldValues", "Oak"))
                .andExpect(redirectedUrl("/admin/listings"));
        Item chair = findByName("Old Chair");
        String firstPhoto = chair.getPhotos().get(0);
        String secondPhoto = chair.getPhotos().get(1);

        mockMvc.perform(get("/admin/listings/" + chair.getId() + "/edit").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Finish\"")))
                .andExpect(content().string(containsString("value=\"Oak\"")))
                .andExpect(content().string(containsString("Save changes")));

        // Validation errors re-render the form with the current photos.
        mockMvc.perform(multipart("/admin/listings/" + chair.getId()).with(csrf()).with(admin())
                        .param("name", "").param("description", "Sturdy.")
                        .param("price", "40.00").param("salePrice", "45.00").param("quantity", "2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Title is required")))
                .andExpect(content().string(containsString("Sale price must be lower")))
                .andExpect(content().string(containsString("Current photos")));

        // A field without values is refused, keeping what was typed.
        mockMvc.perform(multipart("/admin/listings/" + chair.getId()).with(csrf()).with(admin())
                        .param("name", "Old Chair").param("description", "Sturdy.")
                        .param("price", "40.00").param("quantity", "2")
                        .param("fieldNames", "Finish", "Size").param("fieldValues", "Oak", " , "))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Field &quot;Size&quot; needs at least one value.")))
                .andExpect(content().string(containsString("value=\"Size\"")));
        mockMvc.perform(multipart("/admin/listings/" + chair.getId()).with(csrf()).with(admin())
                        .param("name", "Old Chair").param("description", "Sturdy.")
                        .param("price", "40.00").param("quantity", "2")
                        .param("fieldNames", "Size", "size").param("fieldValues", "S", "M"))
                .andExpect(content().string(containsString("There are two fields called &quot;size&quot;.")));

        // Remove the main photo, add one, change fields and put it on sale.
        MockMultipartFile third = new MockMultipartFile("images", "c.jpg", "image/jpeg", new byte[]{3});
        mockMvc.perform(multipart("/admin/listings/" + chair.getId()).file(third).with(csrf()).with(admin())
                        .param("name", "Walnut Chair")
                        .param("description", "Sturdier.")
                        .param("price", "55.50")
                        .param("salePrice", "49.99")
                        .param("quantity", "4")
                        .param("active", "true")
                        .param("fieldNames", "Color", "Size")
                        .param("fieldValues", "Walnut, Black", "Small")
                        .param("removePhotos", firstPhoto))
                .andExpect(redirectedUrl("/admin/listings"));

        Item edited = findByName("Walnut Chair");
        assertThat(edited.getPhotos()).hasSize(2).doesNotContain(firstPhoto);
        assertThat(edited.getImageFile()).isEqualTo(secondPhoto);
        assertThat(edited.getPhotos().get(1)).endsWith(".jpg");
        assertThat(edited.getFields()).extracting(ItemField::getName).containsExactly("Color", "Size");
        assertThat(edited.getFields().get(0).getValues()).containsExactly("Walnut", "Black");
        assertThat(edited.isOnSale()).isTrue();
        mockMvc.perform(get("/images/" + firstPhoto)).andExpect(status().isNotFound());

        // Unticking "Show in the store" sends only the form's hidden "_active" marker, which hides it.
        mockMvc.perform(multipart("/admin/listings/" + chair.getId()).with(csrf()).with(admin())
                        .param("name", "Walnut Chair").param("description", "Sturdier.")
                        .param("price", "55.50").param("quantity", "4").param("_active", "on"))
                .andExpect(redirectedUrl("/admin/listings"));
        mockMvc.perform(get("/"))
                .andExpect(content().string(not(containsString("Walnut Chair"))));
        mockMvc.perform(get("/products/" + chair.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deactivateHidesListingAndActivateBringsItBack() throws Exception {
        mockMvc.perform(multipart("/admin/listings").with(csrf()).with(admin())
                        .param("name", "Wool Scarf")
                        .param("description", "Warm.")
                        .param("price", "18.00")
                        .param("quantity", "5")
                        .param("active", "true"))
                .andExpect(redirectedUrl("/admin/listings"));
        Item scarf = findByName("Wool Scarf");

        mockMvc.perform(get("/admin/listings").with(admin()))
                .andExpect(content().string(containsString("/admin/listings/" + scarf.getId() + "/deactivate")))
                .andExpect(content().string(containsString("data-confirm=\"Deactivate Wool Scarf?")))
                // Confirmation is the in-page dialog, never the browser's blockable confirm().
                .andExpect(content().string(containsString("/js/confirm-dialog.js")))
                .andExpect(content().string(not(containsString("confirm("))));
        mockMvc.perform(get("/js/confirm-dialog.js"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/listings/" + scarf.getId() + "/deactivate").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/listings"));
        assertThat(findByName("Wool Scarf").isActive()).isFalse();
        mockMvc.perform(get("/")).andExpect(content().string(not(containsString("Wool Scarf"))));
        mockMvc.perform(get("/admin/listings").with(admin()))
                .andExpect(content().string(containsString("/admin/listings/" + scarf.getId() + "/activate")));

        mockMvc.perform(post("/admin/listings/" + scarf.getId() + "/activate").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/listings"));
        assertThat(findByName("Wool Scarf").isActive()).isTrue();
        mockMvc.perform(get("/")).andExpect(content().string(containsString("Wool Scarf")));

        // Shoppers can't deactivate anything.
        mockMvc.perform(post("/admin/listings/" + scarf.getId() + "/deactivate").with(csrf()).with(user("shopper")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deactivatedListingCanBeDeleted() throws Exception {
        MockMultipartFile photo = new MockMultipartFile("images", "kite.png", "image/png", new byte[]{9});
        mockMvc.perform(multipart("/admin/listings").file(photo).with(csrf()).with(admin())
                        .param("name", "Paper Kite").param("description", "Flies.")
                        .param("price", "8.00").param("quantity", "3").param("active", "true"))
                .andExpect(redirectedUrl("/admin/listings"));
        Item kite = findByName("Paper Kite");
        String photoPath = kite.getImageFile();

        // Still active: no Delete button, and a hand-made request is refused.
        mockMvc.perform(get("/admin/listings").with(admin()))
                .andExpect(content().string(not(containsString("/admin/listings/" + kite.getId() + "/delete"))));
        mockMvc.perform(post("/admin/listings/" + kite.getId() + "/delete").with(csrf()).with(admin()))
                .andExpect(flash().attribute("errorMessage", "Deactivate \"Paper Kite\" before deleting it."));
        assertThat(itemRepository.findById(kite.getId())).isPresent();

        mockMvc.perform(post("/admin/listings/" + kite.getId() + "/deactivate").with(csrf()).with(admin()));
        mockMvc.perform(get("/admin/listings").with(admin()))
                .andExpect(content().string(containsString("/admin/listings/" + kite.getId() + "/delete")));

        // Never ordered, so it's removed for good, photo included.
        mockMvc.perform(post("/admin/listings/" + kite.getId() + "/delete").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/listings"))
                .andExpect(flash().attribute("successMessage", "Listing \"Paper Kite\" was deleted."));
        assertThat(itemRepository.findById(kite.getId())).isEmpty();
        mockMvc.perform(get("/images/" + photoPath)).andExpect(status().isNotFound());
        mockMvc.perform(get("/admin/listings").with(admin()))
                .andExpect(content().string(not(containsString("Paper Kite"))));
    }

    @Test
    void orderedListingIsKeptForOrderHistoryWhenDeleted() throws Exception {
        mockMvc.perform(multipart("/admin/listings").with(csrf()).with(admin())
                        .param("name", "Clay Vase").param("description", "Glazed.")
                        .param("price", "30.00").param("quantity", "5").param("active", "true"))
                .andExpect(redirectedUrl("/admin/listings"));
        Item vase = findByName("Clay Vase");

        MockHttpSession buyer = new MockHttpSession();
        mockMvc.perform(post("/cart/add").session(buyer).with(csrf()).with(user("jordan"))
                .param("itemId", vase.getId().toString()));
        mockMvc.perform(post("/checkout/place-order").session(buyer).with(csrf()).with(user("jordan"))
                        .param("fullName", "Jordan Lee").param("street", "2 Main St")
                        .param("city", "Austin").param("state", "TX").param("zip", "78701"))
                .andExpect(redirectedUrlPattern("/orders/*"));

        // Someone else still has it in their cart when it's deactivated and deleted.
        MockHttpSession browser = new MockHttpSession();
        mockMvc.perform(post("/cart/add").session(browser).with(csrf()).with(user("taylor"))
                .param("itemId", vase.getId().toString()));

        mockMvc.perform(post("/admin/listings/" + vase.getId() + "/deactivate").with(csrf()).with(admin()));
        mockMvc.perform(post("/admin/listings/" + vase.getId() + "/delete").with(csrf()).with(admin()))
                .andExpect(flash().attribute("successMessage", "Listing \"Clay Vase\" was deleted. Past orders still show it."));

        Item archived = itemRepository.findById(vase.getId()).orElseThrow();
        assertThat(archived.isArchived()).isTrue();
        assertThat(archived.isActive()).isFalse();
        mockMvc.perform(get("/admin/listings").with(admin()))
                .andExpect(content().string(not(containsString("Clay Vase"))));
        mockMvc.perform(get("/")).andExpect(content().string(not(containsString("Clay Vase"))));
        mockMvc.perform(get("/admin/orders").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Clay Vase")));

        // The other shopper's cart drops it instead of breaking.
        mockMvc.perform(get("/cart").session(browser).with(user("taylor")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Clay Vase"))));
    }

    private Item findByName(String name) {
        return itemRepository.findAll().stream()
                .filter(i -> i.getName().equals(name)).findFirst().orElseThrow();
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return user("admin").roles("USER", "ADMIN");
    }
}
