/**
 * <b>R4 — Admin backend. Owner: Figgy ({@code @RFigueroa7410}).</b>
 *
 * <p><b>Requirements owned:</b> A1 a dedicated admin UI, A2 modify all items,
 * A3 create discount codes, A4 create sale items, A5 modify users, A6 show
 * currently placed orders, A7 order history sortable by order date, by
 * customer, and by order size in dollars. Also I1/I2/I4 — setting item
 * images, prices, and adding new items. Templates live in {@code
 * templates/admin/}.
 *
 * <p>This is the largest single block of checklist items in the project.
 *
 * <p><b>A3/A4 must reach the cart.</b> Discount codes and sale items created
 * here have to change what Amir's cart shows (C3, C4). Same data shapes, or
 * both sides lose the checklist item — agree them with him early.
 *
 * <p><b>A6/A7 read, never write.</b> Orders are created by {@code order/}
 * (R5, Alden). These screens query {@code Order} and {@code OrderItem}. A7's
 * three sorts mean those entities must carry an order date, a customer
 * reference, and a dollar total — settle that with Alden before building.
 *
 * <p><b>A5 overlaps R1.</b> Emily owns the customer editing their own account
 * (U2); this is an admin editing anyone. Shared entity, two entry points —
 * talk to her rather than duplicating the form.
 *
 * <p>Admin routes are gated by {@code hasRole("ADMIN")} in {@code
 * config/SecurityConfig.java}, which is Emily's file (R1).
 *
 * <p>Not yours? Changes here auto-request Figgy for review via {@code
 * .github/CODEOWNERS}. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.admin;
