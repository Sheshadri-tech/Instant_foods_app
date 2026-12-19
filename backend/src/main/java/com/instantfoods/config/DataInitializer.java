package com.instantfoods.config;

import com.instantfoods.entity.*;
import com.instantfoods.enums.ApprovalStatus;
import com.instantfoods.enums.DiscountType;
import com.instantfoods.enums.Role;
import com.instantfoods.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final RestaurantRepository restaurantRepository;
    private final FoodCategoryRepository categoryRepository;
    private final FoodItemRepository foodItemRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final CouponRepository couponRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@instantfoods.com}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${app.admin.full-name:Platform Administrator}")
    private String adminFullName;

    @Value("${app.admin.phone:9000000000}")
    private String adminPhone;

    @Value("${app.seed.demo-data:false}")
    private boolean seedDemoData;

    @Override
    @Transactional
    public void run(String... args) {
        initializeAdmin();
        if (seedDemoData) {
            seedDevelopmentCatalog();
        }
    }

    private void initializeAdmin() {
        if (!StringUtils.hasText(adminPassword)) {
            log.info("ADMIN_PASSWORD not set; skipping automatic admin user creation.");
            return;
        }
        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }
        User admin = User.builder()
                .fullName(adminFullName)
                .email(adminEmail)
                .phone(adminPhone)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .active(true)
                .build();
        userRepository.save(admin);
        log.info("Initialized platform administrator account: {}", adminEmail);
    }

    private void seedDevelopmentCatalog() {
        if (restaurantRepository.count() > 0) {
            return;
        }
        log.info("Seeding development sample data for Instant_Foods...");
        String encodedDemoPass = passwordEncoder.encode("Demo@1234");

        User customer = userRepository.findByEmailIgnoreCase("customer@instantfoods.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .fullName("Aarav Sharma")
                        .email("customer@instantfoods.com")
                        .phone("9876543210")
                        .password(encodedDemoPass)
                        .role(Role.CUSTOMER)
                        .active(true)
                        .build()));

        if (addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(customer.getId()).isEmpty()) {
            addressRepository.save(Address.builder()
                    .user(customer)
                    .label("Home")
                    .streetAddress("42 Indiranagar 100 Feet Road")
                    .apartment("Apt 4B")
                    .city("Bengaluru")
                    .state("Karnataka")
                    .postalCode("560038")
                    .landmark("Near Metro Station")
                    .isDefault(true)
                    .build());
        }

        User owner1 = userRepository.findByEmailIgnoreCase("owner1@instantfoods.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .fullName("Priya Nair")
                        .email("owner1@instantfoods.com")
                        .phone("9876543211")
                        .password(encodedDemoPass)
                        .role(Role.RESTAURANT_OWNER)
                        .active(true)
                        .build()));

        User owner2 = userRepository.findByEmailIgnoreCase("owner2@instantfoods.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .fullName("Marco Rossi")
                        .email("owner2@instantfoods.com")
                        .phone("9876543212")
                        .password(encodedDemoPass)
                        .role(Role.RESTAURANT_OWNER)
                        .active(true)
                        .build()));

        User dpUser = userRepository.findByEmailIgnoreCase("delivery1@instantfoods.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .fullName("Vikram Patel")
                        .email("delivery1@instantfoods.com")
                        .phone("9876543213")
                        .password(encodedDemoPass)
                        .role(Role.DELIVERY_PARTNER)
                        .active(true)
                        .build()));

        if (deliveryPartnerRepository.findByUserId(dpUser.getId()).isEmpty()) {
            deliveryPartnerRepository.save(DeliveryPartner.builder()
                    .user(dpUser)
                    .vehicleType("Motorcycle")
                    .vehicleNumber("KA-03-EF-9012")
                    .licenseNumber("DL-KA0320220045")
                    .available(true)
                    .currentLocation("Indiranagar, Bengaluru")
                    .verified(true)
                    .build());
        }

        FoodCategory catBiryani = categoryRepository.save(FoodCategory.builder()
                .name("Biryani & Rice")
                .description("Fragrant basmati rice & dum biryani")
                .imageUrl("https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=400")
                .displayOrder(1).active(true).build());

        FoodCategory catPizza = categoryRepository.save(FoodCategory.builder()
                .name("Pizza & Italian")
                .description("Wood-fired pizzas and fresh pasta")
                .imageUrl("https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400")
                .displayOrder(2).active(true).build());

        FoodCategory catBurger = categoryRepository.save(FoodCategory.builder()
                .name("Burgers & Fries")
                .description("Juicy gourmet burgers and crispy sides")
                .imageUrl("https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400")
                .displayOrder(3).active(true).build());

        FoodCategory catCurry = categoryRepository.save(FoodCategory.builder()
                .name("Curries & Breads")
                .description("Rich gravies and tandoori naan")
                .imageUrl("https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=400")
                .displayOrder(4).active(true).build());

        FoodCategory catDessert = categoryRepository.save(FoodCategory.builder()
                .name("Desserts & Shakes")
                .description("Sweet treats and cold beverages")
                .imageUrl("https://images.unsplash.com/photo-1551024601-bec78aea704b?w=400")
                .displayOrder(5).active(true).build());

        Restaurant r1 = restaurantRepository.save(Restaurant.builder()
                .owner(owner1)
                .name("Spice Garden Kitchen")
                .description("Authentic North & South Indian delicacies crafted with fresh spices.")
                .cuisineType("Indian, Biryani, Tandoor")
                .phone("08041234561")
                .email("contact@spicegarden.com")
                .address("15 Church Street")
                .city("Bengaluru")
                .state("Karnataka")
                .postalCode("560001")
                .imageUrl("https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(23, 30))
                .deliveryFee(new BigDecimal("30.00"))
                .minOrderAmount(new BigDecimal("149.00"))
                .avgPrepTimeMinutes(25)
                .averageRating(new BigDecimal("4.70"))
                .totalReviews(12)
                .isOpen(true)
                .approvalStatus(ApprovalStatus.APPROVED)
                .active(true)
                .build());

        Restaurant r2 = restaurantRepository.save(Restaurant.builder()
                .owner(owner2)
                .name("Bella Napoli Pizzeria")
                .description("Wood-fired sourdough pizzas, handmade pastas, and Italian tiramisu.")
                .cuisineType("Italian, Pizza, Pasta")
                .phone("08041234562")
                .email("hello@bellanapoli.com")
                .address("29 Koramangala 4th Block")
                .city("Bengaluru")
                .state("Karnataka")
                .postalCode("560034")
                .imageUrl("https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=800")
                .openingTime(LocalTime.of(10, 30))
                .closingTime(LocalTime.of(23, 59))
                .deliveryFee(new BigDecimal("40.00"))
                .minOrderAmount(new BigDecimal("199.00"))
                .avgPrepTimeMinutes(20)
                .averageRating(new BigDecimal("4.60"))
                .totalReviews(9)
                .isOpen(true)
                .approvalStatus(ApprovalStatus.APPROVED)
                .active(true)
                .build());

        Restaurant r3 = restaurantRepository.save(Restaurant.builder()
                .owner(owner1)
                .name("Burger Craft House")
                .description("Gourmet smashed burgers, loaded truffle fries, and artisan shakes.")
                .cuisineType("American, Burgers, Fast Food")
                .phone("08041234563")
                .email("orders@burgercraft.com")
                .address("74 HSR Layout Sector 2")
                .city("Bengaluru")
                .state("Karnataka")
                .postalCode("560102")
                .imageUrl("https://images.unsplash.com/photo-1550547660-d9450f859349?w=800")
                .openingTime(LocalTime.of(11, 0))
                .closingTime(LocalTime.of(23, 45))
                .deliveryFee(new BigDecimal("25.00"))
                .minOrderAmount(new BigDecimal("129.00"))
                .avgPrepTimeMinutes(18)
                .averageRating(new BigDecimal("4.50"))
                .totalReviews(7)
                .isOpen(true)
                .approvalStatus(ApprovalStatus.APPROVED)
                .active(true)
                .build());

        foodItemRepository.saveAll(List.of(
                FoodItem.builder().restaurant(r1).category(catBiryani).name("Hyderabadi Chicken Dum Biryani")
                        .description("Slow-cooked saffron basmati rice layered with marinated chicken and raita.")
                        .price(new BigDecimal("289.00"))
                        .imageUrl("https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600")
                        .vegetarian(false).available(true).stockQuantity(50).recommended(true).build(),
                FoodItem.builder().restaurant(r1).category(catCurry).name("Paneer Butter Masala & Garlic Naan")
                        .description("Cottage cheese cubes simmered in velvety tomato-cashew gravy with two garlic naans.")
                        .price(new BigDecimal("249.00"))
                        .imageUrl("https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=600")
                        .vegetarian(true).available(true).stockQuantity(60).recommended(true).build(),
                FoodItem.builder().restaurant(r1).category(catBiryani).name("Subz Veg Dum Biryani")
                        .description("Aromatic vegetable biryani with paneer, saffron, mint, and roasted cashews.")
                        .price(new BigDecimal("229.00"))
                        .imageUrl("https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=600")
                        .vegetarian(true).available(true).stockQuantity(45).recommended(false).build(),
                FoodItem.builder().restaurant(r2).category(catPizza).name("Margherita Classica Pizza")
                        .description("San Marzano tomato sauce, fresh buffalo mozzarella, and basil leaves.")
                        .price(new BigDecimal("349.00"))
                        .imageUrl("https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=600")
                        .vegetarian(true).available(true).stockQuantity(40).recommended(true).build(),
                FoodItem.builder().restaurant(r2).category(catPizza).name("Pepperoni Diavola Pizza")
                        .description("Crispy stone-baked crust topped with spicy pepperoni and chili honey.")
                        .price(new BigDecimal("429.00"))
                        .imageUrl("https://images.unsplash.com/photo-1628840042765-356cda07504e?w=600")
                        .vegetarian(false).available(true).stockQuantity(35).recommended(true).build(),
                FoodItem.builder().restaurant(r2).category(catDessert).name("Classic Italian Tiramisu")
                        .description("Espresso-soaked savoiardi layered with whipped mascarpone cream.")
                        .price(new BigDecimal("199.00"))
                        .imageUrl("https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=600")
                        .vegetarian(true).available(true).stockQuantity(30).recommended(false).build(),
                FoodItem.builder().restaurant(r3).category(catBurger).name("Double Smash Cheeseburger")
                        .description("Two seared patties, aged cheddar, caramelized onions, and house sauce.")
                        .price(new BigDecimal("279.00"))
                        .imageUrl("https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600")
                        .vegetarian(false).available(true).stockQuantity(55).recommended(true).build(),
                FoodItem.builder().restaurant(r3).category(catBurger).name("Crispy Peri-Peri Paneer Burger")
                        .description("Crunchy spiced paneer fillet, jalapeno slaw, and smoky chipotle mayo.")
                        .price(new BigDecimal("239.00"))
                        .imageUrl("https://images.unsplash.com/photo-1550547660-d9450f859349?w=600")
                        .vegetarian(true).available(true).stockQuantity(50).recommended(true).build(),
                FoodItem.builder().restaurant(r3).category(catDessert).name("Belgian Chocolate Shake")
                        .description("Rich dark chocolate gelato spun with cold milk and cocoa nibs.")
                        .price(new BigDecimal("159.00"))
                        .imageUrl("https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=600")
                        .vegetarian(true).available(true).stockQuantity(40).recommended(false).build()
        ));

        if (!couponRepository.existsByCodeIgnoreCase("WELCOME20")) {
            couponRepository.saveAll(List.of(
                    Coupon.builder()
                            .code("WELCOME20")
                            .description("20% off up to Rs.120 on orders above Rs.249")
                            .discountType(DiscountType.PERCENTAGE)
                            .discountValue(new BigDecimal("20.00"))
                            .minOrderAmount(new BigDecimal("249.00"))
                            .maxDiscountAmount(new BigDecimal("120.00"))
                            .startDate(LocalDateTime.now().minusDays(1))
                            .expirationDate(LocalDateTime.now().plusDays(365))
                            .usageLimit(1000)
                            .perCustomerLimit(2)
                            .active(true)
                            .build(),
                    Coupon.builder()
                            .code("FLAT50")
                            .description("Flat Rs.50 off on orders above Rs.199")
                            .discountType(DiscountType.FIXED)
                            .discountValue(new BigDecimal("50.00"))
                            .minOrderAmount(new BigDecimal("199.00"))
                            .maxDiscountAmount(new BigDecimal("50.00"))
                            .startDate(LocalDateTime.now().minusDays(1))
                            .expirationDate(LocalDateTime.now().plusDays(365))
                            .usageLimit(500)
                            .perCustomerLimit(3)
                            .active(true)
                            .build()
            ));
        }
    }
}
