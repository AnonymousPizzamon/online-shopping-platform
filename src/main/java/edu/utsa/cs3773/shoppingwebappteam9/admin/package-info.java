/**
 * <b>R4 — Admin backend. Owner: Figgy ({@code @RFigueroa7410}).</b>
 *
 * <p><b>Requirements owned:</b> A1 a dedicated admin UI, A2 modify all items,
 * A3 create discount codes, A4 create sale items, A5 modify users, A6 show
 * currently placed orders, A7 order history sortable by order date, by
 * customer, and by order size in dollars. Also I4 — adding new items.
 * Templates live in {@code templates/admin/}.
 *
 * <p>This is the largest single block of checklist items in the project.
 * Everything in it is built from the entities in {@code domain/} and
 * {@code catalog/Item} — don't add parallel ones. (The {@code
 * feat/admin-backend} branch has its own {@code Product}, {@code Seller} and
 * {@code CustomerOrder} classes and file uploads; none of that fits this app,
 * so build here instead of merging it.)
 *
 * <p><b>Already done — link to it, don't rebuild it:</b> item management
 * (A2, I4) is at {@code /admin/items}, built by Max in {@code catalog/}. Its
 * form includes the sale price, so <b>A4 is that form's {@code salePrice}
 * field</b> — a sale price set there is what the cart shows.
 *
 * <p><b>Left to build:</b>
 * <ol>
 *   <li><b>A1 — dashboard.</b> {@code GET /admin} → {@code
 *       admin/dashboard.html}, linking to every admin screen. The nav already
 *       shows "Admin" to admins and points here.</li>
 *   <li><b>A3 — discount codes.</b> List, create, edit, delete with
 *       {@code domain.DiscountCodeRepository}. {@code DiscountCode} validates
 *       {@code percentOff} 1–100 and stores codes upper-case; use
 *       {@code @Valid}.</li>
 *   <li><b>A5 — users.</b> List and edit {@code name} and {@code role} with
 *       {@code domain.UserRepository}. Never render the {@code password}
 *       field. Emily owns customers editing themselves (U2) — same entity,
 *       different screen.</li>
 *   <li><b>A6 — current orders</b> and <b>A7 — order history.</b> Read with
 *       {@code order.OrderRepository.findAll(sort)}, which loads each order's
 *       customer for you. A7's three sorts are {@code Sort.by("placedAt")},
 *       {@code Sort.by("customer.name")} and {@code Sort.by("total")}; take
 *       the choice from a request param. {@code order.getOrderNumber()} is the
 *       number customers see. For one order's lines, use
 *       {@code findDetailedById(id)}. Four demo orders are seeded so these
 *       screens have rows to show.</li>
 * </ol>
 *
 * <p><b>Read orders, never write them.</b> Orders are created only by
 * {@code order.OrderService.placeOrder} (R5, Alden).
 *
 * <p>Admin routes are gated by {@code hasRole("ADMIN")} in {@code
 * config/SecurityConfig.java}, which is Emily's file (R1).
 *
 * <p>Not yours? Ask Figgy before editing — these files are owner-only. See
 * the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.admin;
