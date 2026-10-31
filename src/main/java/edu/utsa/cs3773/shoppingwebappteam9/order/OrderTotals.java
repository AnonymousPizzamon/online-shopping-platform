package edu.utsa.cs3773.shoppingwebappteam9.order;

import java.math.BigDecimal;
import java.math.RoundingMode;

import edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode;

/**
 * The one place order money is calculated: discount, then 8.25% tax on what's
 * left (C2, C3).
 *
 * <p>{@code placeOrder} stores the total this produces, so the cart and
 * checkout screens should call {@link #of} too. If they compute their own,
 * the total a customer is shown before placing can differ by a cent from the
 * one that gets saved.
 */
public record OrderTotals(BigDecimal subtotal, BigDecimal discountAmount, BigDecimal tax, BigDecimal total) {

    /** Texas sales tax. Stated once, here — don't retype it in a template. */
    public static final BigDecimal TAX_RATE = new BigDecimal("0.0825");

    /**
     * @param subtotal sum of the line totals at their effective (sale-aware) prices
     * @param discount the applied code, or {@code null} for none
     */
    public static OrderTotals of(BigDecimal subtotal, DiscountCode discount) {
        BigDecimal discountAmount = discount == null
                ? BigDecimal.ZERO.setScale(2)
                : discount.discountOn(subtotal);
        BigDecimal taxable = subtotal.subtract(discountAmount);
        BigDecimal tax = taxable.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        return new OrderTotals(subtotal.setScale(2, RoundingMode.HALF_UP), discountAmount, tax,
                taxable.add(tax).setScale(2, RoundingMode.HALF_UP));
    }
}
