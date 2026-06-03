package rikkei.edu.btth5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rikkei.edu.btth5.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}

