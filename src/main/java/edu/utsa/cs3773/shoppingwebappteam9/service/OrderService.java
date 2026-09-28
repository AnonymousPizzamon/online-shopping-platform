package edu.utsa.cs3773.shoppingwebappteam9.service;

import edu.utsa.cs3773.shoppingwebappteam9.domain.CustomerOrder;
import edu.utsa.cs3773.shoppingwebappteam9.domain.OrderStatus;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Product;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Seller;
import edu.utsa.cs3773.shoppingwebappteam9.repository.OrderRepository;
import edu.utsa.cs3773.shoppingwebappteam9.repository.ProductRepository;
import edu.utsa.cs3773.shoppingwebappteam9.web.dto.OrderForm;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    /**
     * Places an order for the given product and decrements its stock.
     * Throws IllegalArgumentException if there isn't enough stock.
     */
    @Transactional
    public CustomerOrder placeOrder(Long productId, OrderForm form) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        int quantity = form.getQuantity();
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException("Only " + product.getStock() + " left in stock");
        }
        product.setStock(product.getStock() - quantity);

        CustomerOrder order = new CustomerOrder();
        order.setProduct(product);
        order.setSeller(product.getSeller());
        order.setBuyerName(form.getBuyerName().trim());
        order.setBuyerEmail(form.getBuyerEmail().trim());
        order.setQuantity(quantity);
        order.setUnitPrice(product.getPrice());
        if (form.getColor() != null && !form.getColor().isBlank()) {
            order.setColor(form.getColor().trim());
        }
        return orderRepository.save(order);
    }

    public List<CustomerOrder> findForSeller(Seller seller, OrderStatus status, boolean newestFirst) {
        Sort sort = Sort.by(newestFirst ? Sort.Direction.DESC : Sort.Direction.ASC, "createdAt");
        return orderRepository.findBySellerAndStatus(seller, status, sort);
    }

    public long countForSeller(Seller seller, OrderStatus status) {
        return orderRepository.countBySellerAndStatus(seller, status);
    }

    @Transactional
    public CustomerOrder updateStatus(Long orderId, Seller seller, OrderStatus status) {
        // Looking up by id AND seller keeps sellers from touching each other's orders.
        CustomerOrder order = orderRepository.findByIdAndSeller(orderId, seller)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        order.setStatus(status);
        order.setCompletedAt(status == OrderStatus.COMPLETED ? LocalDateTime.now() : null);
        return order;
    }

}
