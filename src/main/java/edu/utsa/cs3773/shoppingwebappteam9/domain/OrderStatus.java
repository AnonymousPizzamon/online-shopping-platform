package edu.utsa.cs3773.shoppingwebappteam9.domain;

/**
 * Whether the admin has finished an {@link Order} (shipped it, handed it
 * over). Every order starts {@code OPEN}; the admin's Orders page moves it to
 * {@code COMPLETED} and back.
 */
public enum OrderStatus {
    OPEN,
    COMPLETED
}
