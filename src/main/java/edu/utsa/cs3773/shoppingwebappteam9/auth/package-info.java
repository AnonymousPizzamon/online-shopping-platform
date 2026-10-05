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
 * <p><b>What's ready to use</b> (R5, in {@code domain/}):
 * <ul>
 *   <li>{@code User} — {@code username}, {@code password} (BCrypt hash),
 *       {@code name}, {@code role} ({@code Role.USER} / {@code Role.ADMIN}).
 *       One name field and <b>no email</b> (decision D2).</li>
 *   <li>{@code UserRepository} — {@code findByUsername},
 *       {@code existsByUsername}, plus the usual {@code save}.</li>
 *   <li>Seeded rows in {@code data.sql}: {@code shopper}, {@code admin},
 *       {@code taylor}, {@code jordan}, all with password {@code password} —
 *       the same logins as today's placeholders, so the existing tests keep
 *       passing when you switch.</li>
 * </ul>
 *
 * <p><b>Left to build:</b>
 * <ol>
 *   <li><b>Real sign-in.</b> In {@code SecurityConfig}, replace the
 *       {@code InMemoryUserDetailsManager} with a {@code UserDetailsService}
 *       that loads {@code UserRepository.findByUsername} and builds the
 *       Spring Security user with {@code .roles(user.getRole().name())}. An
 *       admin needs {@code ADMIN}; the placeholder gave admin both roles, but
 *       nothing checks for {@code USER}.</li>
 *   <li><b>Register (U1).</b> {@code POST /register}: reject a taken username
 *       ({@code existsByUsername}), require matching passwords, hash with the
 *       {@code PasswordEncoder} bean, save with {@code Role.USER}, then
 *       redirect to {@code /login?registered}. {@code register.html} asks for
 *       first name, last name and email; change it to a single <b>Name</b>
 *       field and drop email, since {@code users} has neither.</li>
 *   <li><b>Account edit (U2).</b> {@code POST /account}: change {@code name}
 *       and optionally the password (hash it). Load the user by the signed-in
 *       username. Don't allow changing the username — the session is keyed
 *       on it. Replace the hard-coded values in {@code account.html} with the
 *       user's real ones.</li>
 * </ol>
 *
 * <p><b>{@code AuthController} already serves {@code /login}, {@code
 * /register} and {@code /account}.</b> It is scaffolding — rename it, split
 * it, throw it away. Everything in this package is yours.
 *
 * <p>Not yours? Ask Emily before editing — these files are owner-only. See
 * the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.auth;
