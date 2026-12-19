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
public class RestaurantDashboardResponse {
    private Long restaurantId;
    private String restaurantName;
    private long totalOrders;
    private long pendingOrders;
    private long acceptedOrders;
    private long completedOrders;
    private BigDecimal todayRevenue;
    private BigDecimal monthlyRevenue;
    private List<PopularItemStat> popularFoodItems;
    private List<OrderResponse> recentOrders;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopularItemStat {
        private Long foodItemId;
        private String foodName;
        private long totalOrdered;
        private BigDecimal totalRevenue;
    }
}
