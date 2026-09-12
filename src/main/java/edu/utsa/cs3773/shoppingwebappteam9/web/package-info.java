/**
 * <b>Shared — controllers and view advice. Owner: Nicc ({@code @nicdoescomp})
 * + Alden ({@code @AnonymousPizzamon}).</b>
 *
 * <p>This package is <i>not</i> claimed by any single role, so it falls to the
 * CODEOWNERS default: QA/integration plus infra. Routing is R6 territory and
 * frozen after Week 2 — changes go through Nicc.
 *
 * <p>Feature controllers belong in their own role's package ({@code auth/},
 * {@code catalog/}, {@code cart/}, {@code checkout/}, {@code admin/}, {@code
 * order/}), not here. What lives here is the cross-cutting glue: {@code
 * HomeController}, {@code CurrentUserAdvice}, and anything every area shares.
 *
 * <p>If you are about to add a feature controller here, you probably want your
 * own package instead. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.web;
