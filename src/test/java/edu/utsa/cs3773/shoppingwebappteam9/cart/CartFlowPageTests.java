package edu.utsa.cs3773.shoppingwebappteam9.cart;

import edu.utsa.cs3773.shoppingwebappteam9.catalog.CatalogController;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemService;
import edu.utsa.cs3773.shoppingwebappteam9.checkout.CheckoutController;
import edu.utsa.cs3773.shoppingwebappteam9.checkout.CheckoutService;
import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderTotals;
import edu.utsa.cs3773.shoppingwebappteam9.web.HomeController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Renders the browse → cart → checkout pages through real Thymeleaf with the
 * services mocked, so template/model mismatches fail here instead of in the
 * demo. No database needed.
 */
@WebMvcTest(controllers = {HomeController.class, CatalogController.class,
        CartController.class, CheckoutController.class})
@WithMockUser(username = "shopper")
class CartFlowPageTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ItemService itemService;

    @MockitoBean
    private CartService cartService;

    @MockitoBean
    private CheckoutService checkoutService;

    private Item mug;

    @BeforeEach
    void setUp() {
        mug = new Item("Team Mug", "A mug", new BigDecimal("12.00"), new BigDecimal("9.00"), 5, "mug.png");
        ReflectionTestUtils.setField(mug, "id", 1L);
        when(itemService.search(any(), any())).thenReturn(List.of(mug));
        when(itemService.getActive(anyLong())).thenReturn(mug);

        CartItem line = CartItem.from(mug, 2);
        DiscountCode code = new DiscountCode("TEAM9", 10);
        OrderTotals totals = OrderTotals.of(line.getLineTotal(), code);
        when(cartService.summarize(any())).thenReturn(
                new CartService.CartSummary(List.of(line), totals, code, false));
    }

    @Test
    void catalogPageHasAddToCartButton() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/cart/add\"")))
                .andExpect(content().string(containsString("Add to cart")))
                .andExpect(content().string(containsString("href=\"/cart\"")));
    }

    @Test
    void itemDetailHasAddToCartWithQuantity() throws Exception {
        mvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/cart/add\"")))
                .andExpect(content().string(containsString("max=\"5\"")));
    }

    @Test
    void cartPageShowsTotalsAndPostsDiscountToTheRealRoute() throws Exception {
        mvc.perform(get("/cart"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/checkout/apply-discount\"")))
                .andExpect(content().string(containsString("name=\"returnTo\" value=\"cart\"")))
                // 2 × $9.00 sale price = $18.00, 10% off = $1.80
                .andExpect(content().string(containsString("$18.00")))
                .andExpect(content().string(containsString("-$1.80")))
                .andExpect(content().string(containsString("name=\"quantity\" value=\"1\"")))
                .andExpect(content().string(containsString("name=\"quantity\" value=\"3\"")))
                .andExpect(content().string(not(containsString("$null"))));
    }

    @Test
    void checkoutPageRendersDiscountLine() throws Exception {
        mvc.perform(get("/checkout"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("(TEAM9)")))
                .andExpect(content().string(containsString("-$1.80")));
    }
}
