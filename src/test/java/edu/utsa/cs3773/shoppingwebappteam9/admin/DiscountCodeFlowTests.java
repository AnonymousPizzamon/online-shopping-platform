package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCodeRepository;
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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class DiscountCodeFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DiscountCodeRepository discountCodeRepository;

    @Test
    void adminCreatesCodeThatShoppersCanUse() throws Exception {
        mockMvc.perform(get("/admin/discounts").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("TEAM9")));

        mockMvc.perform(post("/admin/discounts").with(csrf()).with(admin())
                        .param("code", " summer25 ").param("percentOff", "25"))
                .andExpect(redirectedUrl("/admin/discounts"));
        DiscountCode summer = discountCodeRepository.findByCodeIgnoreCase("SUMMER25").orElseThrow();
        assertThat(summer.getCode()).isEqualTo("SUMMER25");
        assertThat(summer.getPercentOff()).isEqualTo(25);

        // A shopper can apply it in the cart, typed in any case.
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/cart/add").session(session).with(csrf()).with(user("shopper"))
                        .param("itemId", "1").param("quantity", "1"))
                .andExpect(redirectedUrl("/cart"));
        mockMvc.perform(post("/checkout/apply-discount").session(session).with(csrf()).with(user("shopper"))
                        .param("code", "Summer25").param("returnTo", "cart"))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeCount(0));

        mockMvc.perform(post("/admin/discounts/" + summer.getId()).with(csrf()).with(admin())
                        .param("percentOff", "30"))
                .andExpect(redirectedUrl("/admin/discounts"));
        assertThat(discountCodeRepository.findById(summer.getId()).orElseThrow().getPercentOff()).isEqualTo(30);

        mockMvc.perform(post("/admin/discounts/" + summer.getId()).with(csrf()).with(admin())
                        .param("percentOff", "150"))
                .andExpect(flash().attribute("errorMessage", "Percent off must be between 1 and 100."));
        assertThat(discountCodeRepository.findById(summer.getId()).orElseThrow().getPercentOff()).isEqualTo(30);

        mockMvc.perform(post("/admin/discounts/" + summer.getId() + "/delete").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/discounts"));
        assertThat(discountCodeRepository.findByCodeIgnoreCase("SUMMER25")).isEmpty();
    }

    @Test
    void invalidCodesAreRejected() throws Exception {
        mockMvc.perform(post("/admin/discounts").with(csrf()).with(admin())
                        .param("code", "team9").param("percentOff", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("That code already exists")));
        mockMvc.perform(post("/admin/discounts").with(csrf()).with(admin())
                        .param("code", "50% OFF!").param("percentOff", "0"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Use 3–30 letters")))
                .andExpect(content().string(containsString("between 1 and 100")));
        assertThat(discountCodeRepository.findByCodeIgnoreCase("50% OFF!")).isEmpty();
    }

    @Test
    void shoppersCantManageCodes() throws Exception {
        mockMvc.perform(get("/admin/discounts").with(user("shopper")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/discounts").with(csrf()).with(user("shopper"))
                        .param("code", "FREEBIE").param("percentOff", "100"))
                .andExpect(status().isForbidden());
        assertThat(discountCodeRepository.findByCodeIgnoreCase("FREEBIE")).isEmpty();
    }

    private static RequestPostProcessor admin() {
        return user("admin").roles("USER", "ADMIN");
    }
}
