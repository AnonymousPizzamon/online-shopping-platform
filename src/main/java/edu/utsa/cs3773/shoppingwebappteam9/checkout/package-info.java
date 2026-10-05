/**
 * <b>R3 — Checkout. Owner: Amir ({@code @zoeeeyyy}).</b>
 *
 * <p><b>Requirements owned:</b> C2 tax at 8.25%, C3 show discount codes and
 * the amount being discounted, and the front half of C5 — the order summary
 * screen ({@code checkout-summary.html}, not {@code order-*.html}, which is
 * R5's).
 *
 * <p>Discount codes are created in {@code admin/} (R4, Figgy, A3). C3 asks
 * for the code <i>and</i> the discounted amount shown explicitly, not just a
 * smaller total.
 *
 * <p><b>Boundary with {@code order/} (R5, Alden):</b> this package builds the
 * arguments and calls {@code OrderService.placeOrder(cart, customer,
 * discount)}, then stops. That method and everything downstream — writing the
 * order, the confirmation page — is Alden's. {@code OrderService} does not
 * belong in this package.
 *
 * <p><b>Stock: don't decrement it here.</b> Decision D1 — placing an order
 * reduces {@code items.quantity}, and that happens <i>inside</i> {@code
 * placeOrder}, in the same transaction as the order insert. If checkout
 * decrements too, every order removes stock twice.
 *
 * <p><b>If stock is short, {@code placeOrder} fails and writes nothing.</b>
 * Show the customer which item ran out and leave the cart intact so they can
 * adjust — not a stack trace. This isn't about two shoppers racing; it is
 * that Figgy can lower an item's quantity (A2) while it sits in a cart, and
 * that ordering an item down to zero and ordering it again would otherwise
 * push {@code quantity} negative. Nicc tests both (Week 8 edge cases:
 * out-of-stock items, zero and negative quantities).
 *
 * <p><b>Not in scope:</b> no payment processing, no shipping or addresses.
 * The order is placed, not paid for.
 *
 * <p>Not yours? Changes here auto-request Amir for review via {@code
 * .github/CODEOWNERS}. Ask him before editing — after the Week 2 freeze these
 * files are owner-only. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.checkout;
