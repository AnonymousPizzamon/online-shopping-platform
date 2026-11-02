package edu.utsa.cs3773.shoppingwebappteam9;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ShopApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void homePageIsPublic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("items"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Shop all products")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Coffee Mug")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("40 available")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Out of stock")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Search by name or description")));
    }

    @Test
    void catalogCanSearchAndSort() throws Exception {
        mockMvc.perform(get("/").param("q", "lamp").param("sort", "PRICE_DESC"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Desk Lamp")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Coffee Mug"))));
    }

    @Test
    void itemDetailIsPublic() throws Exception {
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog/item-detail"));
    }

    @Test
    void missingItemReturnsNotFound() throws Exception {
        mockMvc.perform(get("/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownSortFallsBackToName() throws Exception {
        mockMvc.perform(get("/").param("sort", "not-a-sort"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedSort", "NAME"));
    }

    @Test
    void emptySearchHasClearFeedback() throws Exception {
        mockMvc.perform(get("/").param("q", "does-not-exist"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "No products match your search.")));
    }

    @Test
    void loginPageRenders() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Sign in")));
    }

    @Test
    void accountRedirectsAnonymousUserToLogin() throws Exception {
        mockMvc.perform(get("/account"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "shopper", roles = "USER")
    void accountIsVisibleToSignedInUser() throws Exception {
        mockMvc.perform(get("/account"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("shopper")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
    void adminPagesRenderForAdmin() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/admin/listings")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/admin/orders")));
        mockMvc.perform(get("/admin/listings"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Canvas Backpack")));
        mockMvc.perform(get("/admin/listings/new"))
                .andExpect(status().isOk());
        // The four seeded demo orders are listed, newest first by default.
        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "NEWEST"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("T9-0000")));
        mockMvc.perform(get("/admin/orders").param("sort", "TOTAL_DESC"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "TOTAL_DESC"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
    void adminSeesNoCart() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("href=\"/cart\""))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Add to cart"))));
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Add to cart"))))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/admin/listings/1/edit")));
    }

    @Test
    @WithMockUser(username = "shopper", roles = "USER")
    void shopperStillSeesCart() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/cart\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Add to cart")));
    }

    @Test
    @WithMockUser(username = "shopper", roles = "USER")
    void listingsAndOrdersAreAdminOnly() throws Exception {
        mockMvc.perform(get("/admin/listings"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "shopper", roles = "USER")
    void adminAreaIsForbiddenForPlainUser() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    void demoCredentialsAuthenticate() throws Exception {
        mockMvc.perform(post("/login").with(csrf())
                        .param("username", "shopper")
                        .param("password", "password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
