package rikkei.edu.btth5.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import rikkei.edu.btth5.dto.ReviewCreateRequest;
import rikkei.edu.btth5.dto.ReviewResponse;
import rikkei.edu.btth5.service.ReviewService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReviewResponse createReview(@AuthenticationPrincipal User principal,
                                       @Valid @RequestBody ReviewCreateRequest request) {
        return reviewService.addReview(principal.getUsername(), request);
    }

    @GetMapping("/products/{id}/reviews")
    public List<ReviewResponse> getProductReviews(@PathVariable Long id) {
        return reviewService.getReviewsByProduct(id);
    }
}

