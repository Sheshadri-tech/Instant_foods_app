package com.instantfoods.service.impl;

import com.instantfoods.dto.*;
import com.instantfoods.entity.*;
import com.instantfoods.enums.ApprovalStatus;
import com.instantfoods.exception.BadRequestException;
import com.instantfoods.exception.ResourceNotFoundException;
import com.instantfoods.repository.*;
import com.instantfoods.service.CartService;
import com.instantfoods.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;
    private final CouponService couponService;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .map(cart -> buildCartResponse(cart, userId))
                .orElseGet(this::emptyCartResponse);
    }

    @Override
    @Transactional
    public CartResponse addItem(Long userId, AddCartItemRequest request) {
        FoodItem foodItem = foodItemRepository.findWithDetailsById(request.getFoodItemId())
                .filter(FoodItem::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));

        Restaurant restaurant = foodItem.getRestaurant();
        if (!restaurant.isActive() || restaurant.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("This restaurant is currently unavailable");
        }
        if (!restaurant.isOpen()) {
            throw new BadRequestException("Restaurant is currently closed");
        }
        if (!foodItem.isAvailable() || foodItem.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException("Food item is unavailable or out of stock");
        }

        Cart cart = getOrCreateCart(userId);

        if (cart.getRestaurant() != null &&
                !cart.getRestaurant().getId().equals(restaurant.getId()) &&
                !cart.getItems().isEmpty()) {
            if (!request.isClearExistingCart()) {
                throw new BadRequestException("Your cart already contains items from " + cart.getRestaurant().getName()
                        + ". Clear cart before adding items from another restaurant.");
            }
            cart.getItems().clear();
            cart.setCouponCode(null);
            cartRepository.saveAndFlush(cart);
        }

        cart.setRestaurant(restaurant);

        CartItem existing = cart.getItems().stream()
                .filter(ci -> ci.getFoodItem().getId().equals(foodItem.getId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            int newQty = existing.getQuantity() + request.getQuantity();
            if (foodItem.getStockQuantity() < newQty) {
                throw new BadRequestException("Requested quantity exceeds available stock (" + foodItem.getStockQuantity() + ")");
            }
            existing.setQuantity(newQty);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .foodItem(foodItem)
                    .quantity(request.getQuantity())
                    .build();
            cart.getItems().add(item);
        }

        Cart saved = cartRepository.save(cart);
        return buildCartResponse(saved, userId);
    }

    @Override
    @Transactional
    public CartResponse updateItemQuantity(Long userId, Long cartItemId, UpdateCartItemRequest request) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(cartItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        FoodItem foodItem = item.getFoodItem();
        if (!foodItem.isAvailable() || foodItem.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException("Requested quantity exceeds available stock");
        }
        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        return buildCartResponse(cart, userId);
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long userId, Long cartItemId) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(cartItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        Cart cart = item.getCart();
        cart.getItems().remove(item);
        if (cart.getItems().isEmpty()) {
            cart.setRestaurant(null);
            cart.setCouponCode(null);
        }
        Cart saved = cartRepository.save(cart);
        return buildCartResponse(saved, userId);
    }

    @Override
    @Transactional
    public CartResponse applyCoupon(Long userId, String couponCode) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Your cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Add items to your cart before applying a coupon");
        }
        BigDecimal subtotal = calculateSubtotal(cart);
        couponService.calculateAndValidateDiscount(couponCode, userId, subtotal);
        cart.setCouponCode(couponCode.trim().toUpperCase());
        return buildCartResponse(cartRepository.save(cart), userId);
    }

    @Override
    @Transactional
    public CartResponse removeCoupon(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.setCouponCode(null);
        return buildCartResponse(cartRepository.save(cart), userId);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cart.setRestaurant(null);
            cart.setCouponCode(null);
            cartRepository.save(cart);
        });
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            return cartRepository.save(Cart.builder().user(user).build());
        });
    }

    private BigDecimal calculateSubtotal(Cart cart) {
        return cart.getItems().stream()
                .map(ci -> ci.getFoodItem().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private CartResponse buildCartResponse(Cart cart, Long userId) {
        if (cart.getItems().isEmpty()) {
            return emptyCartResponse();
        }
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(ci -> {
                    FoodItem f = ci.getFoodItem();
                    BigDecimal lineTotal = f.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())).setScale(2, RoundingMode.HALF_UP);
                    return CartItemResponse.builder()
                            .id(ci.getId())
                            .foodItemId(f.getId())
                            .foodName(f.getName())
                            .imageUrl(f.getImageUrl())
                            .vegetarian(f.isVegetarian())
                            .available(f.isAvailable() && f.getStockQuantity() >= ci.getQuantity())
                            .unitPrice(f.getPrice())
                            .quantity(ci.getQuantity())
                            .lineTotal(lineTotal)
                            .build();
                })
                .toList();

        BigDecimal subtotal = calculateSubtotal(cart);
        BigDecimal deliveryFee = cart.getRestaurant() != null ? cart.getRestaurant().getDeliveryFee() : BigDecimal.ZERO;
        BigDecimal taxAmount = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountAmount = BigDecimal.ZERO;
        String activeCoupon = cart.getCouponCode();

        if (StringUtils.hasText(activeCoupon)) {
            try {
                discountAmount = couponService.calculateAndValidateDiscount(activeCoupon, userId, subtotal);
            } catch (BadRequestException ex) {
                activeCoupon = null;
            }
        }

        BigDecimal totalAmount = subtotal.add(deliveryFee).add(taxAmount).subtract(discountAmount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        int totalItems = cart.getItems().stream().mapToInt(CartItem::getQuantity).sum();

        return CartResponse.builder()
                .id(cart.getId())
                .restaurantId(cart.getRestaurant() != null ? cart.getRestaurant().getId() : null)
                .restaurantName(cart.getRestaurant() != null ? cart.getRestaurant().getName() : null)
                .couponCode(activeCoupon)
                .items(itemResponses)
                .totalItems(totalItems)
                .subtotal(subtotal)
                .deliveryFee(deliveryFee)
                .taxAmount(taxAmount)
                .discountAmount(discountAmount)
                .totalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    private CartResponse emptyCartResponse() {
        return CartResponse.builder()
                .items(Collections.emptyList())
                .totalItems(0)
                .subtotal(BigDecimal.ZERO)
                .deliveryFee(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                .build();
    }
}
