package rikkei.edu.btth5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rikkei.edu.btth5.entity.Review;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductIdOrderByCreatedDateDesc(Long productId);
}

