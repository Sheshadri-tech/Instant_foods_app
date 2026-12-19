package com.instantfoods.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private long totalCustomers;
    private long totalRestaurants;
    private long pendingRestaurantApprovals;
    private long totalDeliveryPartners;
    private long totalOrders;
    private long completedOrders;
    private long cancelledOrders;
    private BigDecimal totalPlatformRevenue;
    private List<DailyOrderStat> dailyOrderStats;
    private List<MonthlyRevenueStat> monthlyRevenueStats;
    private List<PopularRestaurantStat> popularRestaurants;
    private List<RestaurantDashboardResponse.PopularItemStat> popularFoodItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyOrderStat {
        private String date;
        private long orders;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyRevenueStat {
        private String month;
        private long orders;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopularRestaurantStat {
        private Long restaurantId;
        private String restaurantName;
        private long orderCount;
        private BigDecimal revenue;
        private BigDecimal averageRating;
    }
}
