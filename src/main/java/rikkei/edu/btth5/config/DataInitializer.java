package rikkei.edu.btth5.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import rikkei.edu.btth5.entity.Order;
import rikkei.edu.btth5.entity.OrderItem;
import rikkei.edu.btth5.entity.OrderStatus;
import rikkei.edu.btth5.entity.Product;
import rikkei.edu.btth5.entity.Review;
import rikkei.edu.btth5.entity.Role;
import rikkei.edu.btth5.entity.User;
import rikkei.edu.btth5.repository.OrderRepository;
import rikkei.edu.btth5.repository.ProductRepository;
import rikkei.edu.btth5.repository.ReviewRepository;
import rikkei.edu.btth5.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository,
                               ProductRepository productRepository,
                               OrderRepository orderRepository,
                               ReviewRepository reviewRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User admin = userRepository.save(new User("admin", passwordEncoder.encode("admin123"), Role.ADMIN));
            User customer = userRepository.save(new User("customer", passwordEncoder.encode("customer123"), Role.CUSTOMER));
            User customer2 = userRepository.save(new User("customer2", passwordEncoder.encode("customer123"), Role.CUSTOMER));

            Product laptop = productRepository.save(new Product("Laptop Pro", "High-performance laptop", new BigDecimal("25000000")));
            Product mouse = productRepository.save(new Product("Wireless Mouse", "Ergonomic mouse", new BigDecimal("500000")));
            Product keyboard = productRepository.save(new Product("Mechanical Keyboard", "RGB keyboard", new BigDecimal("1500000")));

            Order order1 = new Order(customer, LocalDateTime.of(2026, 6, 1, 10, 0), OrderStatus.PAID);
            order1.addItem(new OrderItem(laptop, 1, laptop.getPrice()));
            order1.addItem(new OrderItem(mouse, 2, mouse.getPrice()));
            orderRepository.save(order1);

            Order order2 = new Order(customer, LocalDateTime.of(2026, 6, 3, 14, 30), OrderStatus.PAID);
            order2.addItem(new OrderItem(mouse, 3, mouse.getPrice()));
            orderRepository.save(order2);

            Order order3 = new Order(customer2, LocalDateTime.of(2026, 5, 20, 9, 15), OrderStatus.PAID);
            order3.addItem(new OrderItem(keyboard, 2, keyboard.getPrice()));
            orderRepository.save(order3);

            Order order4 = new Order(customer, LocalDateTime.of(2025, 12, 10, 16, 45), OrderStatus.PAID);
            order4.addItem(new OrderItem(laptop, 1, laptop.getPrice()));
            orderRepository.save(order4);

            Review review = new Review(customer, laptop, 5, "Excellent laptop for development work.");
            reviewRepository.save(review);
        };
    }
}

