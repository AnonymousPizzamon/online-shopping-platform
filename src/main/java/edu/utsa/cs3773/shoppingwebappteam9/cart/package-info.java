/**
 * <b>R3 — Cart. Owner: Amir ({@code @zoeeeyyy}).</b>
 *
 * <p><b>Requirements owned:</b> C1 show items in the cart, C4 indicate when a
 * price is a sale price, and the quantity add/remove/update logic and
 * subtotal that C2 and C5 build on.
 *
 * <p>Sale items are created in {@code admin/} (R4, Figgy, A4) and have to
 * show up here as a sale price — same data shape both sides, or C4 and A4
 * both fail. Agree it with him early.
 *
 * <p><b>The cart does not reserve stock.</b> Decision D1 — {@code
 * items.quantity} drops when the order is placed, not when an item is added
 * here. Checking the quantity against available stock as the customer types
 * is good UX and worth doing, but the real guard is in {@code placeOrder}.
 *
 * <p>Not yours? Changes here auto-request Amir for review via {@code
 * .github/CODEOWNERS}. Ask him before editing — after the Week 2 freeze these
 * files are owner-only. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.cart;
