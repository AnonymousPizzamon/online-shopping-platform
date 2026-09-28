package edu.utsa.cs3773.shoppingwebappteam9.repository;

import edu.utsa.cs3773.shoppingwebappteam9.domain.CustomerOrder;
import edu.utsa.cs3773.shoppingwebappteam9.domain.OrderStatus;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Seller;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    // open-in-view is off, so the product and its images are fetched for the orders page here.
    @EntityGraph(attributePaths = {"product", "product.images"})
    List<CustomerOrder> findBySellerAndStatus(Seller seller, OrderStatus status, Sort sort);

    long countBySellerAndStatus(Seller seller, OrderStatus status);

    Optional<CustomerOrder> findByIdAndSeller(Long id, Seller seller);

}
