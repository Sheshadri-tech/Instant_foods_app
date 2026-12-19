package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.*;
import com.instantfoods.enums.*;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.*;
import com.instantfoods.service.AdminService;
import com.instantfoods.service.NotificationService;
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
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final OrdersRepository ordersRepository;
    private final DeliveryRepository deliveryRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        long totalRestaurants = restaurantRepository.countByActiveTrue();
        long pendingApprovals = restaurantRepository.countByApprovalStatusAndActiveTrue(ApprovalStatus.PENDING);
        long totalDeliveryPartners = deliveryPartnerRepository.count();
        long totalOrders = ordersRepository.count();
        long completedOrders = ordersRepository.countByStatus(OrderStatus.DELIVERED);
        long cancelledOrders = ordersRepository.countByStatus(OrderStatus.CANCELLED)
                + ordersRepository.countByStatus(OrderStatus.REJECTED);
        BigDecimal totalRevenue = ordersRepository.sumTotalAmountByStatus(OrderStatus.DELIVERED);

        LocalDateTime sixMonthsAgo = LocalDate.now().minusMonths(5).withDayOfMonth(1).atStartOfDay();
        List<Orders> recentOrders = ordersRepository.findByCreatedAtGreaterThanEqualOrderByCreatedAtAsc(sixMonthsAgo);

        // Daily stats for last 7 days
        Map<LocalDate, AdminDashboardResponse.DailyOrderStat> dailyMap = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            dailyMap.put(d, AdminDashboardResponse.DailyOrderStat.builder()
                    .date(d.format(DateTimeFormatter.ofPattern("MMM dd")))
                    .orders(0)
                    .revenue(BigDecimal.ZERO)
                    .build());
        }

        // Monthly stats for last 6 months
        Map<YearMonth, AdminDashboardResponse.MonthlyRevenueStat> monthlyMap = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            monthlyMap.put(ym, AdminDashboardResponse.MonthlyRevenueStat.builder()
                    .month(ym.format(DateTimeFormatter.ofPattern("MMM yyyy")))
                    .orders(0)
                    .revenue(BigDecimal.ZERO)
                    .build());
        }

        for (Orders o : recentOrders) {
            LocalDate orderDate = o.getCreatedAt().toLocalDate();
            if (dailyMap.containsKey(orderDate)) {
                AdminDashboardResponse.DailyOrderStat stat = dailyMap.get(orderDate);
                stat.setOrders(stat.getOrders() + 1);
                if (o.getStatus() == OrderStatus.DELIVERED) {
                    stat.setRevenue(stat.getRevenue().add(o.getTotalAmount()));
                }
            }
            YearMonth ym = YearMonth.from(orderDate);
            if (monthlyMap.containsKey(ym)) {
                AdminDashboardResponse.MonthlyRevenueStat mStat = monthlyMap.get(ym);
                mStat.setOrders(mStat.getOrders() + 1);
                if (o.getStatus() == OrderStatus.DELIVERED) {
                    mStat.setRevenue(mStat.getRevenue().add(o.getTotalAmount()));
                }
            }
        }

        List<AdminDashboardResponse.PopularRestaurantStat> popularRestaurants = ordersRepository
                .findTopRestaurants(PageRequest.of(0, 5))
                .stream()
                .map(row -> AdminDashboardResponse.PopularRestaurantStat.builder()
                        .restaurantId(((Number) row[0]).longValue())
                        .restaurantName((String) row[1])
                        .orderCount(((Number) row[2]).longValue())
                        .revenue((BigDecimal) row[3])
                        .averageRating((BigDecimal) row[4])
                        .build())
                .toList();

        List<RestaurantDashboardResponse.PopularItemStat> popularFoodItems = ordersRepository
                .findTopFoodItems(null, PageRequest.of(0, 5))
                .stream()
                .map(row -> RestaurantDashboardResponse.PopularItemStat.builder()
                        .foodItemId(((Number) row[0]).longValue())
                        .foodName((String) row[1])
                        .totalOrdered(((Number) row[2]).longValue())
                        .totalRevenue((BigDecimal) row[3])
                        .build())
                .toList();

        return AdminDashboardResponse.builder()
                .totalCustomers(totalCustomers)
                .totalRestaurants(totalRestaurants)
                .pendingRestaurantApprovals(pendingApprovals)
                .totalDeliveryPartners(totalDeliveryPartners)
                .totalOrders(totalOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .totalPlatformRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .dailyOrderStats(new ArrayList<>(dailyMap.values()))
                .monthlyRevenueStats(new ArrayList<>(monthlyMap.values()))
                .popularRestaurants(popularRestaurants)
                .popularFoodItems(popularFoodItems)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> getAllUsers(Role role, String search, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users;
        if (role != null) {
            users = userRepository.findByRole(role, pageable);
        } else if (StringUtils.hasText(search)) {
            users = userRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(search.trim(), search.trim(), pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        return PagedResponse.from(users.map(DtoMapper::toUserResponse));
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() == Role.ADMIN && !active) {
            throw new BadRequestException("Administrator account cannot be deactivated");
        }
        user.setActive(active);
        return DtoMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RestaurantResponse> getAllRestaurants(ApprovalStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Restaurant> pageData = status != null
                ? restaurantRepository.findByApprovalStatusAndActiveTrue(status, pageable)
                : restaurantRepository.findByActiveTrue(pageable);
        return PagedResponse.from(pageData.map(DtoMapper::toRestaurantResponse));
    }

    @Override
    @Transactional
    public RestaurantResponse approveOrRejectRestaurant(Long restaurantId, ApprovalStatus status) {
        Restaurant restaurant = restaurantRepository.findWithOwnerById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        restaurant.setApprovalStatus(status);
        Restaurant saved = restaurantRepository.save(restaurant);

        notificationService.sendToUser(
                saved.getOwner(),
                "Restaurant " + status.name(),
                "Your restaurant '" + saved.getName() + "' approval status has been updated to " + status.name() + ".",
                NotificationType.GENERAL,
                saved.getId()
        );

        return DtoMapper.toRestaurantResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DeliveryPartnerResponse> getAllDeliveryPartners(int page, int size) {
        return PagedResponse.from(
                deliveryPartnerRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                        .map(DtoMapper::toDeliveryPartnerResponse)
        );
    }

    @Override
    @Transactional
    public DeliveryPartnerResponse verifyDeliveryPartner(Long partnerId, boolean verified) {
        DeliveryPartner dp = deliveryPartnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner not found"));
        dp.setVerified(verified);
        return DtoMapper.toDeliveryPartnerResponse(deliveryPartnerRepository.save(dp));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getAllOrders(int page, int size) {
        return PagedResponse.from(
                ordersRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                        .map(o -> DtoMapper.toOrderResponse(o, false))
        );
    }

    @Override
    @Transactional
    public DeliveryResponse assignDeliveryPartner(Long orderId, Long deliveryPartnerId) {
        Orders order = ordersRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        DeliveryPartner partner = deliveryPartnerRepository.findById(deliveryPartnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner not found"));

        if (!partner.isVerified()) {
            throw new BadRequestException("Delivery partner is not verified");
        }

        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseGet(() -> Delivery.builder()
                        .order(order)
                        .deliveryFeeEarning(order.getDeliveryFee().compareTo(BigDecimal.ZERO) > 0
                                ? order.getDeliveryFee()
                                : new BigDecimal("35.00"))
                        .build());

        delivery.setDeliveryPartner(partner);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedAt(LocalDateTime.now());
        Delivery saved = deliveryRepository.save(delivery);

        notificationService.sendToUser(
                partner.getUser(),
                "New Delivery Assignment",
                "You have been assigned order " + order.getOrderNumber() + " from " + order.getRestaurant().getName() + ".",
                NotificationType.DELIVERY_ASSIGNED,
                saved.getId()
        );
        DeliveryResponse response = DtoMapper.toDeliveryResponse(saved);
        notificationService.publishDeliveryUpdate(partner.getId(), response);
        notificationService.publishOrderUpdate(DtoMapper.toOrderResponse(order, false));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PaymentResponse> getAllPayments(int page, int size) {
        return PagedResponse.from(
                paymentRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                        .map(DtoMapper::toPaymentResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getReports() {
        return getDashboard();
    }
}
