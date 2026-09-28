package edu.utsa.cs3773.shoppingwebappteam9;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Team 9 Shop")));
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
    @WithMockUser(username = "shopper", roles = "USER")
    void adminAreaIsForbiddenForPlainUser() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    void productCatalogIsPublic() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"));
    }

    @Test
    void registerPageRenders() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Create a seller account")));
    }

    @Test
    void registeringCannotClaimADemoUsername() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "admin")
                        .param("email", "someone@example.com")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret1"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("already taken")));
    }

    @Test
    void registeredSellerCanSignInAndSeeSellerPages() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "newseller")
                        .param("email", "newseller@example.com")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret1"))
                .andExpect(redirectedUrl("/login?registered"));

        mockMvc.perform(post("/login").with(csrf())
                        .param("username", "newseller")
                        .param("password", "secret1"))
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/seller/listings").with(user("newseller").roles("USER", "SELLER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("My Listings")));
        mockMvc.perform(get("/seller/orders").with(user("newseller").roles("USER", "SELLER")))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "shopper", roles = "USER")
    void sellerAreaIsForbiddenForNonSeller() throws Exception {
        mockMvc.perform(get("/seller/listings"))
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
