package com.instantfoods.websocket;

import com.instantfoods.entity.DeliveryPartner;
import com.instantfoods.entity.Orders;
import com.instantfoods.entity.Restaurant;
import com.instantfoods.enums.Role;
import com.instantfoods.repository.DeliveryPartnerRepository;
import com.instantfoods.repository.OrdersRepository;
import com.instantfoods.repository.RestaurantRepository;
import com.instantfoods.repository.RevokedTokenRepository;
import com.instantfoods.security.CustomUserDetails;
import com.instantfoods.security.CustomUserDetailsService;
import com.instantfoods.security.JwtTokenProvider;
import com.instantfoods.util.HashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private static final Pattern CUSTOMER_TOPIC = Pattern.compile("^/topic/customers/(\\d+)/notifications$");
    private static final Pattern RESTAURANT_TOPIC = Pattern.compile("^/topic/restaurants/(\\d+)/orders$");
    private static final Pattern DELIVERY_TOPIC = Pattern.compile("^/topic/delivery/(\\d+)/updates$");
    private static final Pattern ORDER_TOPIC = Pattern.compile("^/topic/orders/(\\d+)$");

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final RevokedTokenRepository revokedTokenRepository;
    private final RestaurantRepository restaurantRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final OrdersRepository ordersRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
                throw new AccessDeniedException("Missing WebSocket Authorization token");
            }
            String token = authHeader.substring(7).trim();
            if (!jwtTokenProvider.validateToken(token) ||
                    revokedTokenRepository.existsByTokenHash(HashUtil.sha256Hex(token))) {
                throw new AccessDeniedException("Invalid or revoked WebSocket token");
            }
            String email = jwtTokenProvider.getEmailFromToken(token);
            CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(email);
            if (!userDetails.isEnabled()) {
                throw new AccessDeniedException("User account is disabled");
            }
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            accessor.setUser(auth);
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            CustomUserDetails user = extractUser(accessor);
            String destination = accessor.getDestination();
            authorizeSubscription(user, destination);
        } else if (StompCommand.SEND.equals(accessor.getCommand())) {
            extractUser(accessor);
        }

        return message;
    }

    private CustomUserDetails extractUser(StompHeaderAccessor accessor) {
        if (accessor.getUser() instanceof Authentication auth &&
                auth.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails;
        }
        throw new AccessDeniedException("Unauthenticated WebSocket operation");
    }

    private void authorizeSubscription(CustomUserDetails user, String destination) {
        if (!StringUtils.hasText(destination)) {
            throw new AccessDeniedException("Empty subscription destination");
        }
        if (user.getRole() == Role.ADMIN) {
            return;
        }

        Matcher customerMatcher = CUSTOMER_TOPIC.matcher(destination);
        if (customerMatcher.matches()) {
            Long customerId = Long.parseLong(customerMatcher.group(1));
            if (!customerId.equals(user.getId())) {
                throw new AccessDeniedException("Cannot subscribe to another customer's notifications");
            }
            return;
        }

        Matcher restaurantMatcher = RESTAURANT_TOPIC.matcher(destination);
        if (restaurantMatcher.matches()) {
            Long restaurantId = Long.parseLong(restaurantMatcher.group(1));
            Restaurant restaurant = restaurantRepository.findWithOwnerById(restaurantId)
                    .orElseThrow(() -> new AccessDeniedException("Restaurant not found"));
            if (!restaurant.getOwner().getId().equals(user.getId())) {
                throw new AccessDeniedException("Cannot subscribe to another restaurant's orders");
            }
            return;
        }

        Matcher deliveryMatcher = DELIVERY_TOPIC.matcher(destination);
        if (deliveryMatcher.matches()) {
            Long partnerId = Long.parseLong(deliveryMatcher.group(1));
            DeliveryPartner partner = deliveryPartnerRepository.findById(partnerId)
                    .orElseThrow(() -> new AccessDeniedException("Delivery partner not found"));
            if (!partner.getUser().getId().equals(user.getId())) {
                throw new AccessDeniedException("Cannot subscribe to another partner's delivery updates");
            }
            return;
        }

        Matcher orderMatcher = ORDER_TOPIC.matcher(destination);
        if (orderMatcher.matches()) {
            Long orderId = Long.parseLong(orderMatcher.group(1));
            Orders order = ordersRepository.findDetailedById(orderId)
                    .orElseThrow(() -> new AccessDeniedException("Order not found"));
            boolean isCustomer = order.getCustomer().getId().equals(user.getId());
            boolean isOwner = order.getRestaurant().getOwner().getId().equals(user.getId());
            boolean isAssignedPartner = order.getDelivery() != null
                    && order.getDelivery().getDeliveryPartner() != null
                    && order.getDelivery().getDeliveryPartner().getUser().getId().equals(user.getId());
            if (!isCustomer && !isOwner && !isAssignedPartner) {
                throw new AccessDeniedException("Cannot subscribe to this order's updates");
            }
            return;
        }

        throw new AccessDeniedException("Unauthorized WebSocket subscription destination: " + destination);
    }
}
