/**
 * <b>Mixed ownership — read before editing.</b>
 *
 * <p>{@code SecurityConfig.java} is <b>Emily's</b> ({@code @emilymonge}, R1) —
 * it is listed individually in {@code .github/CODEOWNERS}. Auth rules, the
 * login form, and the {@code hasRole("ADMIN")} gate all live there.
 *
 * <p>Anything else added to this package falls to the CODEOWNERS default:
 * Nicc ({@code @nicdoescomp}) + Alden ({@code @AnonymousPizzamon}).
 *
 * <p>Adding an admin route and need it gated? That is a change to Emily's
 * file, not yours — ask her. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.config;
