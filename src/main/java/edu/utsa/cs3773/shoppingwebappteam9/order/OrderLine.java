package edu.utsa.cs3773.shoppingwebappteam9.order;

/**
 * One cart line handed to {@link OrderService#placeOrder(java.util.List, edu.utsa.cs3773.shoppingwebappteam9.domain.User,
 * edu.utsa.cs3773.shoppingwebappteam9.domain.DiscountCode, edu.utsa.cs3773.shoppingwebappteam9.domain.ShippingAddress)}.
 * The same item can appear on several lines with different options
 * (a red one and a blue one).
 *
 * @param options what the customer picked, e.g. "Color: Red"; null or "" for none
 */
public record OrderLine(long itemId, int quantity, String options) {
}
