package com.instantfoods.service;

import com.instantfoods.dto.*;

import java.math.BigDecimal;
import java.util.List;

public interface RestaurantService {
    PagedResponse<RestaurantResponse> searchRestaurants(String search, String cuisine, BigDecimal minRating,
                                                          Boolean openOnly, BigDecimal maxDeliveryFee,
                                                          int page, int size, String sortBy, String sortDir);
    RestaurantResponse getRestaurantById(Long id);
    List<RestaurantResponse> getMyRestaurants(Long ownerId);
    RestaurantResponse createRestaurant(Long ownerId, RestaurantRequest request);
    RestaurantResponse updateRestaurant(Long userId, boolean isAdmin, Long restaurantId, RestaurantRequest request);
    RestaurantResponse toggleAvailability(Long ownerId, Long restaurantId, boolean isOpen);
    void deleteRestaurant(Long userId, boolean isAdmin, Long restaurantId);
    RestaurantDashboardResponse getDashboard(Long ownerId, Long restaurantId);
}
