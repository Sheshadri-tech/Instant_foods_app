package com.instantfoods.service;

import com.instantfoods.dto.*;

public interface ReviewService {
    ReviewResponse createReview(Long customerId, ReviewRequest request);
    ReviewResponse updateReview(Long customerId, Long reviewId, ReviewRequest request);
    void deleteReview(Long userId, boolean isAdmin, Long reviewId);
    PagedResponse<ReviewResponse> getRestaurantReviews(Long restaurantId, int page, int size);
    PagedResponse<ReviewResponse> getAllReviewsForAdmin(int page, int size);
    ReviewResponse moderateReview(Long reviewId, ModerateReviewRequest request);
}
