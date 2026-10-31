/**
 * <b>R3 — Checkout. Owner: Amir ({@code @zoeeeyyy}).</b>
 *
 * <p><b>Requirements owned:</b> C2 tax at 8.25%, C3 show discount codes and
 * the amount being discounted, and the front half of C5 — the order summary
 * screen before placing.
 *
 * <p>C3 asks for the code <i>and</i> the discounted amount shown explicitly,
 * not just a smaller total.
 *
 * <p><b>What's ready to use:</b>
 * <ul>
 *   <li>{@code domain.DiscountCodeRepository.findByCodeIgnoreCase(code)} —
 *       real codes, created in Figgy's admin (A3). Seeded: {@code TEAM9}
 *       (10%) and {@code SAVE20} (20%).</li>
 *   <li>{@code order.OrderTotals.of(subtotal, discount)} — the discount
 *       amount, 8.25% tax and total, for the cart and summary screens.</li>
 *   <li>{@code domain.UserRepository.findByUsername(authentication.getName())}
 *       — the customer to pass to {@code placeOrder}.</li>
 *   <li>{@code order.OrderService.placeOrder(quantitiesByItemId, customer,
 *       discount)} — see below.</li>
 * </ul>
 *
 * <p><b>Placing the order.</b> Call {@code placeOrder} with the cart's item
 * id → quantity map, the customer, and the applied code (or {@code null}).
 * Then:
 * <ul>
 *   <li><b>On success:</b> empty the cart and {@code return
 *       "redirect:/orders/" + order.getId();}. That's the confirmation page
 *       ({@code order-confirmation.html}, R5). Remove the mock {@code
 *       /order-summary} route and {@code order-summary.html} — they're
 *       replaced by it.</li>
 *   <li><b>On {@code InsufficientStockException}:</b> nothing was written and
 *       no stock was taken. Leave the cart as it is and show the customer
 *       {@code e.getItemName()} and {@code e.getAvailable()}, not a stack
 *       trace. This is how an item an admin lowered or deactivated while it
 *       sat in the cart surfaces.</li>
 * </ul>
 *
 * <p>Keep the applied discount code in the session alongside the cart, so it
 * carries from the cart page through checkout to {@code placeOrder}.
 *
 * <p><b>Stock: don't decrement it here.</b> Decision D1 — {@code placeOrder}
 * reduces {@code items.quantity} itself. If checkout decrements too, every
 * order removes stock twice.
 *
 * <p><b>Not in scope:</b> no payment processing, no shipping or addresses.
 * The order is placed, not paid for.
 *
 * <p>Not yours? Ask Amir before editing — these files are owner-only. See
 * the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.checkout;
