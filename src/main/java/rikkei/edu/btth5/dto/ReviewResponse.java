package rikkei.edu.btth5.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long userId,
        String username,
        Long productId,
        String productName,
        int rating,
        String comment,
        LocalDateTime createdDate
) {
}

