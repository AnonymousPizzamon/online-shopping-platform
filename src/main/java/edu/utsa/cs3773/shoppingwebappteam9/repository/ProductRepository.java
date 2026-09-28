package edu.utsa.cs3773.shoppingwebappteam9.repository;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Product;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Seller;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // open-in-view is off, so anything a template renders has to be fetched here.
    @EntityGraph(attributePaths = "images")
    List<Product> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "images")
    List<Product> findBySellerOrderByCreatedAtDesc(Seller seller);

}
