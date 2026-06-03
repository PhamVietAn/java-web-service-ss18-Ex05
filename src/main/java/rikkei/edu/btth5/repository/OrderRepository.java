package rikkei.edu.btth5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rikkei.edu.btth5.entity.Order;
import rikkei.edu.btth5.entity.OrderStatus;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerUsernameAndStatus(String username, OrderStatus status);

    List<Order> findByStatus(OrderStatus status);
}

