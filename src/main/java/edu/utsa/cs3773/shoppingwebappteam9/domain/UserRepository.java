package edu.utsa.cs3773.shoppingwebappteam9.domain;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Shared lookup for accounts: sign-in (R1), user management (R4), checkout's customer (R3). */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
