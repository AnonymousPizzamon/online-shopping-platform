package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Order;
import edu.utsa.cs3773.shoppingwebappteam9.domain.OrderStatus;
import edu.utsa.cs3773.shoppingwebappteam9.order.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * A6/A7: every placed order, split into open and completed. Orders are created
 * only by order.OrderService; the admin changes nothing but their status.
 */
@Service
public class AdminOrderService {

    /** The sorts the Orders page offers; the request param falls back to NEWEST. */
    public enum OrderSort {
        NEWEST(Sort.by(Sort.Direction.DESC, "placedAt")),
        OLDEST(Sort.by(Sort.Direction.ASC, "placedAt")),
        CUSTOMER(Sort.by("customer.name").and(Sort.by(Sort.Direction.DESC, "placedAt"))),
        TOTAL_DESC(Sort.by(Sort.Direction.DESC, "total")),
        TOTAL_ASC(Sort.by(Sort.Direction.ASC, "total"));

        private final Sort sort;

        OrderSort(Sort sort) {
            this.sort = sort;
        }

        public static OrderSort fromRequest(String value) {
            try {
                return valueOf(value.toUpperCase());
            } catch (RuntimeException e) {
                return NEWEST;
            }
        }
    }

    private final OrderRepository orderRepository;

    public AdminOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<Order> find(OrderStatus status, OrderSort sort) {
        List<Order> orders = orderRepository.findAll(sort.sort).stream()
                .filter(order -> order.getStatus() == status)
                .toList();
        // open-in-view is off: touch each line's item now so the page can show it.
        orders.forEach(order -> order.getItems().forEach(line -> line.getItem().getName()));
        return orders;
    }

    @Transactional(readOnly = true)
    public long count(OrderStatus status) {
        return orderRepository.findAll().stream().filter(order -> order.getStatus() == status).count();
    }

    /** One order with its customer, lines and items loaded, for the details page. */
    @Transactional(readOnly = true)
    public Order findDetailed(long id) {
        return orderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional
    public Order updateStatus(long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        order.setStatus(status);
        return order;
    }
}
