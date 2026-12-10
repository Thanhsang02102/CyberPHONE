package cyberphone.com.review.restController;

import cyberphone.com.account.service.RequestAccess;
import cyberphone.com.favorite.service.FavoriteService;
import cyberphone.com.review.service.ReviewService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CommunityRestControllerTest {
    private static final String TOKEN = "Bearer verified-token";

    private final RequestAccess access = mock(RequestAccess.class);
    private final ReviewService reviews = mock(ReviewService.class);
    private final CommunityRestController controller =
            new CommunityRestController(access, mock(FavoriteService.class), reviews);

    @Test
    void reviewQueueAllowsManagersAndAdministrators() {
        controller.moderationQueue(TOKEN, 0, 1);

        verify(access).requirePermission(TOKEN, "REVIEW_MODERATE");
        verify(reviews).moderationQueue(0, 1);
    }

    @Test
    void reviewModerationAllowsManagersAndAdministrators() {
        controller.approveReview(TOKEN, 42);
        controller.rejectReview(TOKEN, 43);

        verify(access, org.mockito.Mockito.times(2)).requirePermission(TOKEN, "REVIEW_MODERATE");
        verify(reviews).moderate(0, 42, true);
        verify(reviews).moderate(0, 43, false);
    }
}
