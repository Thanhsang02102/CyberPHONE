package cyberphone.com.review.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import cyberphone.com.common.service.ReviewIdAllocator;
import cyberphone.com.order.repository.OrderItemRepository;
import cyberphone.com.review.repository.ProductReviewRepository;
import cyberphone.com.review.service.ReviewService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * TC-REV-01: with cyberphone.sprint5.community-writes-enabled=false, a review write
 * must return HTTP 503 (SERVICE_UNAVAILABLE) before any repository/JPA access.
 */
class ReviewServiceImplDisabledFlagTest {

    private ReviewServiceImpl service(boolean enabled) {
        return new ReviewServiceImpl(
                mock(ProductReviewRepository.class),
                mock(OrderItemRepository.class),
                mock(EntityManager.class),
                mock(ReviewIdAllocator.class),
                enabled);
    }

    @Test
    void createReturns503WhenCommunityWritesDisabled() {
        ReviewServiceImpl svc = service(false);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> svc.create(7L, new ReviewService.Submit(1L, 5, "ok")));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
    }

    @Test
    void updateReturns503WhenCommunityWritesDisabled() {
        ReviewServiceImpl svc = service(false);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> svc.update(7L, 99L, new ReviewService.Submit(1L, 4, "edit")));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
    }
}
