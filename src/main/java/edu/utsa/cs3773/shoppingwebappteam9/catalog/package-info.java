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
 * <p>Not yours? Changes here auto-request Max for review via {@code
 * .github/CODEOWNERS}. Ask him before editing — after the Week 2 freeze these
 * files are owner-only. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.catalog;
