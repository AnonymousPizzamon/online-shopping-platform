package edu.utsa.cs3773.shoppingwebappteam9.domain;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Written by admin (A3), read by the cart (C3). */
public interface DiscountCodeRepository extends JpaRepository<DiscountCode, Long> {

    Optional<DiscountCode> findByCodeIgnoreCase(String code);
}
