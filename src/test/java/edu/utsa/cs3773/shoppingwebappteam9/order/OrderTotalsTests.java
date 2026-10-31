package edu.utsa.cs3773.shoppingwebappteam9.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;
import org.junit.jupiter.api.Test;

/** Unit tests for the order money math; no Docker needed. */
class OrderTotalsTests {

    @Test
    void taxesTheSubtotalWhenThereIsNoDiscount() {
        OrderTotals totals = OrderTotals.of(new BigDecimal("100.00"), null);

        assertThat(totals.discountAmount()).isEqualByComparingTo("0.00");
        assertThat(totals.tax()).isEqualByComparingTo("8.25");
        assertThat(totals.total()).isEqualByComparingTo("108.25");
    }

    @Test
    void appliesTheDiscountBeforeTax() {
        OrderTotals totals = OrderTotals.of(new BigDecimal("100.00"), new DiscountCode("TEAM9", 10));

        assertThat(totals.discountAmount()).isEqualByComparingTo("10.00");
        assertThat(totals.tax()).isEqualByComparingTo("7.43"); // 90.00 × 0.0825 = 7.425 → 7.43
        assertThat(totals.total()).isEqualByComparingTo("97.43");
    }

    @Test
    void roundsEveryAmountToTheCent() {
        OrderTotals totals = OrderTotals.of(new BigDecimal("9.99"), new DiscountCode("SAVE20", 20));

        assertThat(totals.discountAmount()).isEqualByComparingTo("2.00"); // 1.998
        assertThat(totals.tax()).isEqualByComparingTo("0.66");            // 7.99 × 0.0825 = 0.659…
        assertThat(totals.total()).isEqualByComparingTo("8.65");
        assertThat(totals.total().scale()).isEqualTo(2);
    }

    @Test
    void storedAmountsReproduceTheTax() {
        // Order.getTax() derives tax as total − (subtotal − discount); it must
        // agree with the tax shown before the order was placed.
        OrderTotals totals = OrderTotals.of(new BigDecimal("37.47"), new DiscountCode("SAVE20", 20));

        assertThat(totals.total().subtract(totals.subtotal().subtract(totals.discountAmount())))
                .isEqualByComparingTo(totals.tax());
    }

    @Test
    void discountCodesAreCaseInsensitive() {
        assertThat(new DiscountCode("  team9 ", 10).getCode()).isEqualTo("TEAM9");
    }
}
