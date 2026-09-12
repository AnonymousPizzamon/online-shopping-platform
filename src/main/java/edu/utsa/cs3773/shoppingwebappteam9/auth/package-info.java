/**
 * <b>R1 — User accounts + auth. Owner: Emily ({@code @emilymonge}).</b>
 *
 * <p><b>Requirements owned:</b> U1 register for an account, U2 change account
 * information (name etc.). {@code config/SecurityConfig.java} is Emily's too,
 * even though it sits elsewhere — including the {@code hasRole("ADMIN")} gate
 * that Figgy's admin screens depend on.
 *
 * <p><b>U2 overlaps A5.</b> Figgy's admin can modify users too. Same entity,
 * two entry points: this one is the customer editing themselves, his is an
 * admin editing anyone. Don't build two separate user forms without talking.
 *
 * <p>The demo accounts in {@code SecurityConfig} are placeholders — replace
 * them with a JPA-backed {@code UserDetailsService} once {@code domain.User}
 * exists (R5, Alden).
 *
 * <p>Not yours? Changes here auto-request Emily for review via {@code
 * .github/CODEOWNERS}. Ask her before editing — after the Week 2 freeze these
 * files are owner-only. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.auth;
