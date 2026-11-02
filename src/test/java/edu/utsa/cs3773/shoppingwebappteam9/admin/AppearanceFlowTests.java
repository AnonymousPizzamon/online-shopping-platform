package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AppearanceFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SiteSettingsService siteSettingsService;

    @AfterEach
    void resetLook() {
        // Other test classes share this database and expect the default name.
        siteSettingsService.reset();
    }

    @Test
    void defaultsMatchTheOriginalLook() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("<title>Home · Team 9 Shop</title>")))
                .andExpect(content().string(containsString("data-bs-theme=\"light\"")))
                .andExpect(content().string(containsString("CS 3773 · Team 9")));
    }

    @Test
    void adminChangesNameAndColorsForEveryPage() throws Exception {
        mockMvc.perform(get("/admin/appearance").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Team 9 Shop\"")));

        mockMvc.perform(post("/admin/appearance").with(csrf()).with(admin())
                        .param("storeName", "Rocky's Goods")
                        .param("footerText", "Handmade in San Antonio")
                        .param("accentColor", "#FF9900")
                        .param("navbarColor", "#1a1a2e")
                        .param("backgroundColor", "#16213e")
                        .param("font", "SERIF"))
                .andExpect(redirectedUrl("/admin/appearance"));

        assertThat(siteSettingsService.current().getAccentColor()).isEqualTo("#ff9900");

        // Shoppers see it everywhere, signed in or not.
        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("<title>Home · Rocky&#39;s Goods</title>")))
                .andExpect(content().string(containsString("Browse the current Rocky&#39;s Goods catalog.")))
                .andExpect(content().string(containsString("Handmade in San Antonio")))
                .andExpect(content().string(containsString("--bs-primary: #ff9900;")))
                .andExpect(content().string(containsString("Georgia")))
                // Dark background and header switch Bootstrap to dark mode; a light accent gets black button text.
                .andExpect(content().string(containsString("<html lang=\"en\" data-bs-theme=\"dark\">")))
                .andExpect(content().string(containsString("--bs-btn-color: #000000;")))
                .andExpect(content().string(not(containsString("Team 9 Shop"))));
        mockMvc.perform(get("/products/1"))
                .andExpect(content().string(containsString("Rocky&#39;s Goods")));
    }

    @Test
    void invalidValuesAreRejected() throws Exception {
        mockMvc.perform(post("/admin/appearance").with(csrf()).with(admin())
                        .param("storeName", " ")
                        .param("footerText", "Footer")
                        .param("accentColor", "red; } body { display:none")
                        .param("navbarColor", "#ffffff")
                        .param("backgroundColor", "#ffffff")
                        .param("font", "SYSTEM"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Store name is required")))
                .andExpect(content().string(containsString("Pick a color")));
        assertThat(siteSettingsService.current().getStoreName()).isEqualTo("Team 9 Shop");
    }

    @Test
    void resetRestoresDefaults() throws Exception {
        mockMvc.perform(post("/admin/appearance").with(csrf()).with(admin())
                        .param("storeName", "Temporary")
                        .param("footerText", "Footer")
                        .param("accentColor", "#123456")
                        .param("navbarColor", "#ffffff")
                        .param("backgroundColor", "#ffffff")
                        .param("font", "SYSTEM"))
                .andExpect(redirectedUrl("/admin/appearance"));
        mockMvc.perform(post("/admin/appearance/reset").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/appearance"));
        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("Team 9 Shop")))
                .andExpect(content().string(not(containsString("Temporary"))));
    }

    @Test
    void onlyAdminCanChangeAppearance() throws Exception {
        mockMvc.perform(get("/admin/appearance").with(user("shopper")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/appearance/reset").with(csrf()).with(user("shopper")))
                .andExpect(status().isForbidden());
    }

    private static RequestPostProcessor admin() {
        return user("admin").roles("USER", "ADMIN");
    }
}
