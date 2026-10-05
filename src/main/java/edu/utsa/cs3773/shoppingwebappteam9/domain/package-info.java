/**
 * <b>R5 — Shared JPA entities. Owner: Alden ({@code @AnonymousPizzamon}).</b>
 *
 * <p>{@code User}, {@code DiscountCode}, {@code Order}, {@code OrderItem} —
 * used by every area of the app, which is why one person writes them rather
 * than five. The fifth table, items, is {@code catalog.Item}: Max built it
 * with the catalog, and the order lines point at it rather than at a second
 * copy here.
 *
 * <p>{@code UserRepository} and {@code DiscountCodeRepository} live here too,
 * because more than one area reads each. {@code OrderRepository} is in
 * {@code order/}.
 *
 * <p>The columns and the decisions behind them are in
 * {@code TeamDocs/SCHEMA.md}. The <i>schema</i> these express is owned by the
 * whole team, so changes get announced to everyone <i>and</i> reviewed by
 * Alden. Need a column? Say so in the group chat first, then open the PR.
 *
 * <p>Not yours? Changes here auto-request Alden for review via {@code
 * .github/CODEOWNERS}. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.domain;
