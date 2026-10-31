/**
 * <b>R5 — Order placement and persistence. Owner: Alden ({@code
 * @AnonymousPizzamon}).</b>
 *
 * <p><b>Requirements owned:</b> the back half of C5 (allow the order to be
 * placed) and X1 (database driven). Template: {@code
 * order-confirmation.html}; the {@code order-*} prefix is reserved here.
 *
 * <p><b>Keep the confirmation page minimal — decided, don't expand it.</b>
 * C5's "summary of order" is Amir's checkout screen, <i>before</i> placing;
 * no checklist item asks for a page after. It exists only because a POST has
 * to land somewhere and an empty cart reads as a crash, which costs UI/UX
 * (20% of the grade). Order number, the line items, the total, a link home.
 * Nothing more.
 *
 * <p><b>Boundary with {@code checkout/} (R3, Amir):</b> both roles were
 * written down as owning "order placement and persistence," so the split is a
 * method, not a sentence. Amir's code builds the arguments and calls {@code
 * OrderService.placeOrder(cart, customer, discount)}; that method and
 * everything downstream is Alden's. {@code OrderService} lives here, never in
 * {@code checkout/}.
 *
 * <p><b>{@code placeOrder} decrements stock.</b> Decision D1 — it reduces
 * {@code items.quantity} by the ordered amount. Checkout does not decrement;
 * if both sides do it, every order removes stock twice.
 *
 * <p>Check each line against available quantity first, and if one is short,
 * fail without writing anything — {@code checkout/} (R3) owns showing that to
 * the customer. <b>Quantity must never go negative.</b> Keep the check, the
 * inserts and the decrement in one {@code @Transactional} method so a failure
 * part-way through can't leave stock taken with no order to show for it.
 *
 * <p><b>Boundary with {@code admin/} (R4, Figgy):</b> this package <i>stores</i>
 * orders; Figgy <i>displays</i> them. Currently-placed orders (A6) and order
 * history (A7) are admin screens that read these rows. A7 must sort by order
 * date, by customer, and by dollar total — so {@code Order} has to carry all
 * three. Agree those fields with Figgy before writing the entity.
 *
 * <p><b>Not in scope:</b> there is no customer-facing order history in the
 * project description. Do not build one. Payment and shipping are out too.
 *
 * <p><b>As built:</b> {@code OrderService.placeOrder} (the seam),
 * {@code OrderTotals} (the money math, shared with the cart),
 * {@code InsufficientStockException}, {@code OrderRepository} (also read by
 * admin), {@code OrderController} serving {@code /orders/{id}} to the
 * order's customer or an admin, and {@code DemoOrderSeedData}. How to call
 * them is in {@code TeamDocs/CONTRACTS.md}, section 4.
 *
 * <p>Not yours? Ask Alden before editing. See the Ownership section of the
 * README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.order;
