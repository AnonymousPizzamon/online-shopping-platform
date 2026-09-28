package edu.utsa.cs3773.shoppingwebappteam9.repository;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Seller;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerRepository extends JpaRepository<Seller, Long> {

    Optional<Seller> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

}
