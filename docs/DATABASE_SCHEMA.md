# Instant_Foods – Database Schema & Hibernate ORM Reference

Database: `instant_foods_db` (MySQL 8, `InnoDB`, `utf8mb4_unicode_ci`)

## Entities & Tables

| # | Entity | Table | Key Columns & Constraints |
|---|---|---|---|
| 1 | `User` | `users` | `id` (PK), `email` (UK), `phone` (UK), `role`, `active` |
| 2 | `Address` | `addresses` | `id` (PK), `user_id` (FK → `users.id`), `is_default` |
| 3 | `Restaurant` | `restaurants` | `id` (PK), `owner_id` (FK → `users.id`), `approval_status`, `average_rating` |
| 4 | `FoodCategory` | `food_categories` | `id` (PK), `restaurant_id` (nullable FK → `restaurants.id`) |
| 5 | `FoodItem` | `food_items` | `id` (PK), `restaurant_id` (FK), `category_id` (FK), `price` `DECIMAL(10,2)` |
| 6 | `Cart` | `carts` | `id` (PK), `user_id` (UK, FK), `restaurant_id` (FK) |
| 7 | `CartItem` | `cart_items` | `id` (PK), `cart_id` (FK), `food_item_id` (FK), UK `(cart_id, food_item_id)` |
| 8 | `Orders` | `orders` | `id` (PK), `order_number` (UK), `customer_id`, `restaurant_id`, `status`, `total_amount` |
| 9 | `OrderItem` | `order_items` | `id` (PK), `order_id` (FK), `food_item_id` (FK), price & name snapshots |
| 10 | `Payment` | `payments` | `id` (PK), `order_id` (UK, FK), `payment_status`, `razorpay_order_id`, `razorpay_payment_id` |
| 11 | `DeliveryPartner` | `delivery_partners` | `id` (PK), `user_id` (UK, FK), `available`, `total_earnings` |
| 12 | `Delivery` | `deliveries` | `id` (PK), `order_id` (UK, FK), `delivery_partner_id` (FK), `status` |
| 13 | `Review` | `reviews` | `id` (PK), `customer_id`, `restaurant_id`, `order_id`, UK `(customer_id, order_id)` |
| 14 | `Coupon` | `coupons` | `id` (PK), `code` (UK), `discount_type`, `discount_value`, `usage_limit` |
| 15 | `CouponUsage` | `coupon_usages` | `id` (PK), `coupon_id` (FK), `user_id` (FK), `order_id` (FK) |
| 16 | `Notification` | `notifications` | `id` (PK), `user_id` (FK), `type`, `is_read` |
| 17 | `Complaint` | `complaints` | `id` (PK), `user_id` (FK), `order_id` (FK), `status` |
| 18 | `RefreshToken` / `RevokedToken` | `refresh_tokens`, `revoked_tokens` | Secure refresh & JWT logout revocation |

## N+1 Prevention & Integrity
- Repository methods use `@EntityGraph` and `JOIN FETCH` on detailed lookups.
- All monetary columns use `DECIMAL(10, 2)` mapped to `BigDecimal`.
- Order items store `food_name_snapshot` and `unit_price_snapshot` so historical orders remain immutable if menu prices change.
- Schema DDL is provided in `database/schema.sql`, and production profile uses `spring.jpa.hibernate.ddl-auto=validate`.
