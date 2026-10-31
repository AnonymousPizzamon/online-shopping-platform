/**
 * <b>R2 — Items / catalog + search. Owner: Max ({@code @Maxsav7}).</b>
 *
 * <p><b>Requirements owned:</b> I1 show item images, I2 show price, I3 show
 * available quantity, S1 search by item/description, S2 sort by price, S3
 * sort by availability.
 *
 * <p><b>I3 is the one people lose.</b> The description calls it out in
 * capitals: available quantity must appear <i>on the main sale page</i>, not
 * after clicking through to detail. Putting it only on the detail page fails
 * the item.
 *
 * <p>Item images live in {@code static/images/} and are referenced by
 * filename only — the database stores the filename, and there is no upload
 * handling. Figgy's admin (R4) sets images, prices, and quantities; this
 * package displays them.
 *
 * <p><b>Left to build: "Add to cart."</b> No page links to the cart yet, so
 * nothing a customer browses can be bought. Add a form to the item detail
 * page (and the main sale page if it fits) that posts to
 * {@code /cart/add} with {@code itemId} and {@code quantity} — Amir's route,
 * same names on both sides. Hide it, or disable it, when
 * {@code !item.available}. Anonymous visitors get sent to sign in first,
 * since the cart requires login (decision D6).
 *
 * <p>{@code Item} is also the {@code items} table for everyone else: order
 * lines (R5) point at it and the cart (R3) reads its prices. Renaming one of
 * its fields breaks their code, so say so first.
 *
 * <p>Not yours? Ask Max before editing — these files are owner-only. See the
 * Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.catalog;
