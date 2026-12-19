-- Instant_Foods Sample Seed Data
-- Note: Admin and demo accounts are also initialized securely via DataInitializer when enabled.
-- Password for all seeded demo users below: Demo@1234 (BCrypt hash)

USE instant_foods_db;

INSERT INTO users (id, full_name, email, phone, password, role, active, profile_image_url, created_at, updated_at)
VALUES
(1, 'Aarav Sharma', 'customer@instantfoods.com', '9876543210', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', TRUE, 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200', NOW(6), NOW(6)),
(2, 'Priya Nair', 'owner1@instantfoods.com', '9876543211', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'RESTAURANT_OWNER', TRUE, 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200', NOW(6), NOW(6)),
(3, 'Marco Rossi', 'owner2@instantfoods.com', '9876543212', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'RESTAURANT_OWNER', TRUE, 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200', NOW(6), NOW(6)),
(4, 'Vikram Patel', 'delivery1@instantfoods.com', '9876543213', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'DELIVERY_PARTNER', TRUE, 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200', NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE email = VALUES(email);

INSERT INTO addresses (id, user_id, label, street_address, apartment, city, state, postal_code, landmark, is_default, created_at, updated_at)
VALUES
(1, 1, 'Home', '42 Indiranagar 100 Feet Road', 'Apt 4B', 'Bengaluru', 'Karnataka', '560038', 'Near Metro Station', TRUE, NOW(6), NOW(6)),
(2, 1, 'Work', '88 MG Road Tech Park', 'Floor 7', 'Bengaluru', 'Karnataka', '560001', 'Opposite Central Mall', FALSE, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE label = VALUES(label);

INSERT INTO delivery_partners (id, user_id, vehicle_type, vehicle_number, license_number, available, current_location, total_earnings, completed_deliveries, rating, verified, created_at, updated_at)
VALUES
(1, 4, 'Motorcycle', 'KA-03-EF-9012', 'DL-KA0320220045', TRUE, 'Indiranagar, Bengaluru', 2450.00, 48, 4.90, TRUE, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE vehicle_number = VALUES(vehicle_number);

INSERT INTO restaurants (id, owner_id, name, description, cuisine_type, phone, email, address, city, state, postal_code, image_url, opening_time, closing_time, delivery_fee, min_order_amount, avg_prep_time_minutes, average_rating, total_reviews, is_open, approval_status, active, created_at, updated_at)
VALUES
(1, 2, 'Spice Garden Kitchen', 'Authentic North & South Indian delicacies crafted with fresh spices and slow-cooked curries.', 'Indian, Biryani, Tandoor', '08041234561', 'contact@spicegarden.com', '15 Church Street', 'Bengaluru', 'Karnataka', '560001', 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800', '09:00:00', '23:30:00', 30.00, 149.00, 25, 4.70, 2, TRUE, 'APPROVED', TRUE, NOW(6), NOW(6)),
(2, 3, 'Bella Napoli Pizzeria', 'Wood-fired sourdough pizzas, fresh handmade pastas, and classic Italian tiramisu.', 'Italian, Pizza, Pasta', '08041234562', 'hello@bellanapoli.com', '29 Koramangala 4th Block', 'Bengaluru', 'Karnataka', '560034', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=800', '10:30:00', '23:59:00', 40.00, 199.00, 20, 4.60, 1, TRUE, 'APPROVED', TRUE, NOW(6), NOW(6)),
(3, 2, 'Burger Craft House', 'Gourmet smashed burgers, loaded truffle fries, and thick artisan milkshakes.', 'American, Burgers, Fast Food', '08041234563', 'orders@burgercraft.com', '74 HSR Layout Sector 2', 'Bengaluru', 'Karnataka', '560102', 'https://images.unsplash.com/photo-1550547660-d9450f859349?w=800', '11:00:00', '23:45:00', 25.00, 129.00, 18, 4.50, 1, TRUE, 'APPROVED', TRUE, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO food_categories (id, name, description, image_url, restaurant_id, active, display_order, created_at, updated_at)
VALUES
(1, 'Biryani & Rice', 'Fragrant basmati rice & dum biryani', 'https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=400', NULL, TRUE, 1, NOW(6), NOW(6)),
(2, 'Pizza & Italian', 'Wood-fired pizzas and fresh pasta', 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400', NULL, TRUE, 2, NOW(6), NOW(6)),
(3, 'Burgers & Fries', 'Juicy gourmet burgers and crispy sides', 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400', NULL, TRUE, 3, NOW(6), NOW(6)),
(4, 'Curries & Breads', 'Rich gravies and tandoori naan', 'https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=400', NULL, TRUE, 4, NOW(6), NOW(6)),
(5, 'Desserts & Shakes', 'Sweet treats and cold beverages', 'https://images.unsplash.com/photo-1551024601-bec78aea704b?w=400', NULL, TRUE, 5, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO food_items (id, restaurant_id, category_id, name, description, price, image_url, vegetarian, available, stock_quantity, preparation_time_minutes, recommended, active, created_at, updated_at)
VALUES
(1, 1, 1, 'Hyderabadi Chicken Dum Biryani', 'Slow-cooked saffron basmati rice layered with marinated chicken, caramelized onions, and raita.', 289.00, 'https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600', FALSE, TRUE, 50, 20, TRUE, TRUE, NOW(6), NOW(6)),
(2, 1, 4, 'Paneer Butter Masala & Garlic Naan', 'Cottage cheese cubes simmered in velvety tomato-cashew gravy served with two butter garlic naans.', 249.00, 'https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=600', TRUE, TRUE, 60, 15, TRUE, TRUE, NOW(6), NOW(6)),
(3, 1, 1, 'Subz Veg Dum Biryani', 'Aromatic vegetable biryani with paneer, saffron, mint, and roasted cashews.', 229.00, 'https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=600', TRUE, TRUE, 45, 18, FALSE, TRUE, NOW(6), NOW(6)),
(4, 2, 2, 'Margherita Classica Pizza', 'San Marzano tomato sauce, fresh buffalo mozzarella, basil leaves, and extra virgin olive oil.', 349.00, 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=600', TRUE, TRUE, 40, 15, TRUE, TRUE, NOW(6), NOW(6)),
(5, 2, 2, 'Pepperoni Diavola Pizza', 'Crispy stone-baked crust topped with spicy pepperoni, mozzarella, and chili honey drizzle.', 429.00, 'https://images.unsplash.com/photo-1628840042765-356cda07504e?w=600', FALSE, TRUE, 35, 18, TRUE, TRUE, NOW(6), NOW(6)),
(6, 2, 5, 'Classic Italian Tiramisu', 'Espresso-soaked savoiardi layered with whipped mascarpone cream and Dutch cocoa.', 199.00, 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=600', TRUE, TRUE, 30, 5, FALSE, TRUE, NOW(6), NOW(6)),
(7, 3, 3, 'Double Smash Cheeseburger', 'Two seared patties, aged cheddar, caramelized onions, pickles, and house burger sauce in brioche.', 279.00, 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600', FALSE, TRUE, 55, 12, TRUE, TRUE, NOW(6), NOW(6)),
(8, 3, 3, 'Crispy Peri-Peri Paneer Burger', 'Crunchy spiced paneer fillet, jalapeño slaw, melted cheese, and smoky chipotle mayo.', 239.00, 'https://images.unsplash.com/photo-1550547660-d9450f859349?w=600', TRUE, TRUE, 50, 12, TRUE, TRUE, NOW(6), NOW(6)),
(9, 3, 5, 'Belgian Chocolate Shake', 'Rich dark chocolate gelato spun with cold milk and topped with cocoa nibs.', 159.00, 'https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=600', TRUE, TRUE, 40, 5, FALSE, TRUE, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO coupons (id, code, description, discount_type, discount_value, min_order_amount, max_discount_amount, start_date, expiration_date, usage_limit, used_count, per_customer_limit, active, created_at, updated_at)
VALUES
(1, 'WELCOME20', '20% off up to Rs.120 on orders above Rs.249', 'PERCENTAGE', 20.00, 249.00, 120.00, DATE_SUB(NOW(6), INTERVAL 30 DAY), DATE_ADD(NOW(6), INTERVAL 365 DAY), 1000, 0, 2, TRUE, NOW(6), NOW(6)),
(2, 'FLAT50', 'Flat Rs.50 off on orders above Rs.199', 'FIXED', 50.00, 199.00, 50.00, DATE_SUB(NOW(6), INTERVAL 30 DAY), DATE_ADD(NOW(6), INTERVAL 365 DAY), 500, 0, 3, TRUE, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE code = VALUES(code);
