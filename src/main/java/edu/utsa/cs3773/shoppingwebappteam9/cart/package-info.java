/**
 * <b>R3 — Cart. Owner: Amir ({@code @zoeeeyyy}).</b>
 *
 * <p><b>Requirements owned:</b> C1 show items in the cart, C4 indicate when a
 * price is a sale price, and the quantity add/remove/update logic and
 * subtotal that C2 and C5 build on.
 *
 * <p><b>The cart does not reserve stock.</b> Decision D1 — {@code
 * items.quantity} drops when the order is placed, not when an item is added
 * here. Checking the quantity against available stock as the customer types
 * is good UX and worth doing, but the real guard is in {@code placeOrder}.
 *
 * <p><b>Login is required to have a cart</b> (decision D6). {@code /cart/**}
 * is not on the public list in {@code SecurityConfig}, so leave it that way.
 *
 * <p><b>What's ready to use:</b>
 * <ul>
 *   <li>{@code catalog.Item} / {@code catalog.ItemService.getActive(id)} —
 *       real items. Use {@code getEffectivePrice()} for the price,
 *       {@code isOnSale()} and {@code getPrice()} to show the sale (C4), and
 *       {@code getAvailableQuantity()} to cap quantities. Figgy's admin sets
 *       {@code salePrice} on this same row, so A4 reflects here
 *       automatically.</li>
 *   <li>{@code order.OrderTotals.of(subtotal, discount)} — subtotal,
 *       discount, tax and total as {@code BigDecimal}. {@code placeOrder}
 *       stores exactly what this returns.</li>
 * </ul>
 *
 * <p><b>Left to build</b> — the cart today is the Week 2 mock in {@code
 * controller/CartController} and {@code model/CartItem}:
 * <ol>
 *   <li>Keep only <b>item id → quantity</b> in the session (a
 *       {@code LinkedHashMap<Long, Integer>}), and look each item up when
 *       rendering. Copies of names and prices go stale when an admin edits
 *       the item.</li>
 *   <li>Add <b>{@code POST /cart/add}</b> with params {@code itemId} and
 *       {@code quantity} (default 1), redirecting to {@code /cart}. Max's
 *       item pages post to it — there is no "Add to cart" button anywhere
 *       yet, so nothing reaches the cart until both sides exist.</li>
 *   <li>Money in {@code BigDecimal} through {@code OrderTotals} — drop the
 *       {@code double} math and the local {@code TAX_RATE}.</li>
 *   <li>Move the cart code into this package and checkout code into
 *       {@code checkout/}, so the files sit with their owner.</li>
 * </ol>
 *
 * <p>Not yours? Ask Amir before editing — these files are owner-only. See
 * the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.cart;
