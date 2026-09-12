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
 * HomeController} (just {@code /}), {@code CurrentUserAdvice}, and anything
 * every area shares.
 *
 * <p>{@code /login} and {@code /account} used to live in {@code
 * HomeController} and now sit in {@code auth/AuthController}, so Emily can
 * build R1 without editing a file she does not own. If you find yourself
 * adding a route here for someone else's page, move it to their package
 * instead — that is the mistake this one already made.
 *
 * <p>If you are about to add a feature controller here, you probably want your
 * own package instead. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.web;
