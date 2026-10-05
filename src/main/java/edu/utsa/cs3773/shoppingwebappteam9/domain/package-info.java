/**
 * <b>R5 — Shared JPA entities. Owner: Alden ({@code @AnonymousPizzamon}).</b>
 *
 * <p>{@code User}, {@code Item}, {@code Order}, {@code OrderItem}, {@code
 * DiscountCode} — used by every area of the app, which is why one person
 * writes them rather than five.
 *
 * <p><b>The schema is not agreed yet.</b> The proposal — columns, types, and
 * five open decisions — is in {@code TeamDocs/SCHEMA.md}. Read and reply there
 * before writing a query against these classes.
 *
 * <p>The <i>schema</i> these express is owned by the whole team, so changes
 * get announced to everyone <i>and</i> reviewed by Alden. Need a column? Say
 * so in the group chat first, then open the PR.
 *
 * <p>Not yours? Changes here auto-request Alden for review via {@code
 * .github/CODEOWNERS}. See the Ownership section of the README.
 */
package edu.utsa.cs3773.shoppingwebappteam9.domain;
