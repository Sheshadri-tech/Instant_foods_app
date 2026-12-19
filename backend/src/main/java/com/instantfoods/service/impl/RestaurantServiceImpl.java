package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.Orders;
import com.instantfoods.entity.Restaurant;
import com.instantfoods.entity.User;
import com.instantfoods.enums.ApprovalStatus;
import com.instantfoods.enums.OrderStatus;
import com.instantfoods.exception.ForbiddenException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.OrdersRepository;
import com.instantfoods.repository.RestaurantRepository;
import com.instantfoods.repository.UserRepository;
import com.instantfoods.service.RestaurantService;
import com.instantfoods.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final OrdersRepository ordersRepository;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RestaurantResponse> searchRestaurants(String search, String cuisine, BigDecimal minRating,
                                                                 Boolean openOnly, BigDecimal maxDeliveryFee,
                                                                 int page, int size, String sortBy, String sortDir) {
        String resolvedSort = StringUtils.hasText(sortBy) ? sortBy : "averageRating";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(direction, resolvedSort));

        String cleanSearch = StringUtils.hasText(search) ? search.trim() : null;
        String cleanCuisine = StringUtils.hasText(cuisine) ? cuisine.trim() : null;

        Page<RestaurantResponse> results = restaurantRepository.searchApprovedRestaurants(
                ApprovalStatus.APPROVED,
                cleanSearch,
                cleanCuisine,
                minRating,
                openOnly,
                maxDeliveryFee,
                pageable
        ).map(DtoMapper::toRestaurantResponse);

        return PagedResponse.from(results);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findWithOwnerById(id)
                .filter(Restaurant::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        return DtoMapper.toRestaurantResponse(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getMyRestaurants(Long ownerId) {
        return restaurantRepository.findByOwnerIdAndActiveTrueOrderByCreatedAtDesc(ownerId)
                .stream()
                .map(DtoMapper::toRestaurantResponse)
                .toList();
    }

    @Override
    @Transactional
    public RestaurantResponse createRestaurant(Long ownerId, RestaurantRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner account not found"));

        Restaurant restaurant = Restaurant.builder()
                .owner(owner)
                .name(request.getName().trim())
                .description(request.getDescription())
                .cuisineType(request.getCuisineType().trim())
                .phone(request.getPhone().trim())
                .email(request.getEmail())
                .address(request.getAddress().trim())
                .city(request.getCity().trim())
                .state(request.getState().trim())
                .postalCode(request.getPostalCode().trim())
                .imageUrl(request.getImageUrl())
                .openingTime(request.getOpeningTime())
                .closingTime(request.getClosingTime())
                .deliveryFee(request.getDeliveryFee())
                .minOrderAmount(request.getMinOrderAmount())
                .avgPrepTimeMinutes(request.getAvgPrepTimeMinutes() != null ? request.getAvgPrepTimeMinutes() : 25)
                .isOpen(request.isOpen())
                .approvalStatus(ApprovalStatus.PENDING)
                .active(true)
                .build();

        return DtoMapper.toRestaurantResponse(restaurantRepository.save(restaurant));
    }

    @Override
    @Transactional
    public RestaurantResponse updateRestaurant(Long userId, boolean isAdmin, Long restaurantId, RestaurantRequest request) {
        Restaurant restaurant = findOwnedRestaurant(userId, isAdmin, restaurantId);

        restaurant.setName(request.getName().trim());
        restaurant.setDescription(request.getDescription());
        restaurant.setCuisineType(request.getCuisineType().trim());
        restaurant.setPhone(request.getPhone().trim());
        restaurant.setEmail(request.getEmail());
        restaurant.setAddress(request.getAddress().trim());
        restaurant.setCity(request.getCity().trim());
        restaurant.setState(request.getState().trim());
        restaurant.setPostalCode(request.getPostalCode().trim());
        restaurant.setImageUrl(request.getImageUrl());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        restaurant.setDeliveryFee(request.getDeliveryFee());
        restaurant.setMinOrderAmount(request.getMinOrderAmount());
        if (request.getAvgPrepTimeMinutes() != null) {
            restaurant.setAvgPrepTimeMinutes(request.getAvgPrepTimeMinutes());
        }
        restaurant.setOpen(request.isOpen());

        return DtoMapper.toRestaurantResponse(restaurantRepository.save(restaurant));
    }

    @Override
    @Transactional
    public RestaurantResponse toggleAvailability(Long ownerId, Long restaurantId, boolean isOpen) {
        Restaurant restaurant = findOwnedRestaurant(ownerId, false, restaurantId);
        restaurant.setOpen(isOpen);
        return DtoMapper.toRestaurantResponse(restaurantRepository.save(restaurant));
    }

    @Override
    @Transactional
    public void deleteRestaurant(Long userId, boolean isAdmin, Long restaurantId) {
        Restaurant restaurant = findOwnedRestaurant(userId, isAdmin, restaurantId);
        restaurant.setActive(false);
        restaurant.setOpen(false);
        restaurantRepository.save(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantDashboardResponse getDashboard(Long ownerId, Long restaurantId) {
        Restaurant restaurant = findOwnedRestaurant(ownerId, false, restaurantId);

        long totalOrders = ordersRepository.countByRestaurantId(restaurantId);
        long pendingOrders = ordersRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.ORDER_PLACED);
        long acceptedOrders = ordersRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.ORDER_CONFIRMED)
                + ordersRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.PREPARING)
                + ordersRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.READY_FOR_PICKUP);
        long completedOrders = ordersRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.DELIVERED);

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        BigDecimal todayRevenue = ordersRepository.sumRestaurantRevenueSince(restaurantId, OrderStatus.DELIVERED, startOfToday);
        BigDecimal monthlyRevenue = ordersRepository.sumRestaurantRevenueSince(restaurantId, OrderStatus.DELIVERED, startOfMonth);

        List<RestaurantDashboardResponse.PopularItemStat> popularItems = ordersRepository
                .findTopFoodItems(restaurantId, PageRequest.of(0, 5))
                .stream()
                .map(row -> RestaurantDashboardResponse.PopularItemStat.builder()
                        .foodItemId(((Number) row[0]).longValue())
                        .foodName((String) row[1])
                        .totalOrdered(((Number) row[2]).longValue())
                        .totalRevenue((BigDecimal) row[3])
                        .build())
                .toList();

        List<OrderResponse> recentOrders = ordersRepository
                .findByRestaurantIdOrderByCreatedAtDesc(restaurantId, PageRequest.of(0, 10))
                .stream()
                .map(o -> DtoMapper.toOrderResponse(o, false))
                .toList();

        return RestaurantDashboardResponse.builder()
                .restaurantId(restaurant.getId())
                .restaurantName(restaurant.getName())
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .acceptedOrders(acceptedOrders)
                .completedOrders(completedOrders)
                .todayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO)
                .monthlyRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO)
                .popularFoodItems(popularItems)
                .recentOrders(recentOrders)
                .build();
    }

    private Restaurant findOwnedRestaurant(Long userId, boolean isAdmin, Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findWithOwnerById(restaurantId)
                .filter(Restaurant::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        if (!isAdmin && !restaurant.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to manage this restaurant");
        }
        return restaurant;
    }
}
