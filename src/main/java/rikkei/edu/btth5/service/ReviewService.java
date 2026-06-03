package rikkei.edu.btth5.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rikkei.edu.btth5.dto.ReviewCreateRequest;
import rikkei.edu.btth5.dto.ReviewResponse;
import rikkei.edu.btth5.entity.Order;
import rikkei.edu.btth5.entity.OrderStatus;
import rikkei.edu.btth5.entity.Product;
import rikkei.edu.btth5.entity.Review;
import rikkei.edu.btth5.entity.User;
import rikkei.edu.btth5.repository.OrderRepository;
import rikkei.edu.btth5.repository.ProductRepository;
import rikkei.edu.btth5.repository.ReviewRepository;
import rikkei.edu.btth5.repository.UserRepository;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         UserRepository userRepository,
                         ProductRepository productRepository,
                         OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public ReviewResponse addReview(String username, ReviewCreateRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (user.getRole() != rikkei.edu.btth5.entity.Role.CUSTOMER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only CUSTOMER can review products");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        boolean purchased = orderRepository.findByCustomerUsernameAndStatus(username, OrderStatus.PAID)
                .stream()
                .map(Order::getItems)
                .flatMap(List::stream)
                .anyMatch(item -> item.getProduct().getId().equals(product.getId()));

        if (!purchased) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer can only review purchased products");
        }

        Review review = new Review(user, product, request.rating(), request.comment());
        Review saved = reviewRepository.save(review);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return reviewRepository.findByProductIdOrderByCreatedDateDesc(productId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getUser().getId(),
                review.getUser().getUsername(),
                review.getProduct().getId(),
                review.getProduct().getName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedDate()
        );
    }
}

