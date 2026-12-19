package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.FoodItem;
import com.instantfoods.entity.Orders;
import com.instantfoods.entity.Restaurant;
import com.instantfoods.entity.Review;
import com.instantfoods.enums.OrderStatus;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ConflictException;
import com.instantfoods.exception.ForbiddenException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.FoodItemRepository;
import com.instantfoods.repository.OrdersRepository;
import com.instantfoods.repository.RestaurantRepository;
import com.instantfoods.repository.ReviewRepository;
import com.instantfoods.service.ReviewService;
import com.instantfoods.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrdersRepository ordersRepository;
    private final FoodItemRepository foodItemRepository;
    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional
    public ReviewResponse createReview(Long customerId, ReviewRequest request) {
        Orders order = ordersRepository.findDetailedById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("You can only review your own orders");
        }
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new BadRequestException("Only delivered orders are eligible for reviews");
        }
        if (reviewRepository.existsByCustomerIdAndOrderId(customerId, order.getId())) {
            throw new ConflictException("You have already reviewed this order");
        }

        FoodItem foodItem = null;
        if (request.getFoodItemId() != null) {
            foodItem = foodItemRepository.findById(request.getFoodItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));
        }

        Review review = Review.builder()
                .customer(order.getCustomer())
                .restaurant(order.getRestaurant())
                .order(order)
                .foodItem(foodItem)
                .rating(request.getRating())
                .comment(request.getComment())
                .approved(true)
                .build();

        Review saved = reviewRepository.save(review);
        recalculateRestaurantRating(order.getRestaurant());
        return DtoMapper.toReviewResponse(saved);
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(Long customerId, Long reviewId, ReviewRequest request) {
        Review review = reviewRepository.findWithDetailsById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (!review.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("You can only edit your own reviews");
        }
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        Review saved = reviewRepository.save(review);
        recalculateRestaurantRating(review.getRestaurant());
        return DtoMapper.toReviewResponse(saved);
    }

    @Override
    @Transactional
    public void deleteReview(Long userId, boolean isAdmin, Long reviewId) {
        Review review = reviewRepository.findWithDetailsById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (!isAdmin && !review.getCustomer().getId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to delete this review");
        }
        Restaurant restaurant = review.getRestaurant();
        reviewRepository.delete(review);
        reviewRepository.flush();
        recalculateRestaurantRating(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ReviewResponse> getRestaurantReviews(Long restaurantId, int page, int size) {
        Page<ReviewResponse> reviews = reviewRepository
                .findByRestaurantIdAndApprovedTrueOrderByCreatedAtDesc(restaurantId, PageRequest.of(page, size))
                .map(DtoMapper::toReviewResponse);
        return PagedResponse.from(reviews);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ReviewResponse> getAllReviewsForAdmin(int page, int size) {
        return PagedResponse.from(
                reviewRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                        .map(DtoMapper::toReviewResponse)
        );
    }

    @Override
    @Transactional
    public ReviewResponse moderateReview(Long reviewId, ModerateReviewRequest request) {
        Review review = reviewRepository.findWithDetailsById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        review.setApproved(request.isApproved());
        review.setAdminReply(request.getAdminReply());
        Review saved = reviewRepository.save(review);
        recalculateRestaurantRating(review.getRestaurant());
        return DtoMapper.toReviewResponse(saved);
    }

    private void recalculateRestaurantRating(Restaurant restaurant) {
        Double avg = reviewRepository.calculateAverageRatingForRestaurant(restaurant.getId());
        long count = reviewRepository.countByRestaurantIdAndApprovedTrue(restaurant.getId());
        restaurant.setAverageRating(avg != null ? BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        restaurant.setTotalReviews((int) count);
        restaurantRepository.save(restaurant);
    }
}
