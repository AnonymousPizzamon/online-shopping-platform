package edu.utsa.cs3773.shoppingwebappteam9.domain;

/**
 * The one role a user holds (decision D4). Stored by name, so the column reads
 * {@code USER} or {@code ADMIN} — the same strings {@code SecurityConfig}
 * passes to {@code .roles(...)}, which adds the {@code ROLE_} prefix itself.
 */
public enum Role {
    USER,
    ADMIN
}
