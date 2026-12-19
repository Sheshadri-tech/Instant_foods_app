# Instant_Foods – REST API Documentation

Base URL: `http://localhost:8080/api`  
Interactive OpenAPI / Swagger UI: `http://localhost:8080/swagger-ui.html`

All responses follow the envelope:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2026-12-19T12:00:00"
}
```

## 1. Authentication (`/api/auth`)
- `POST /api/auth/register` — Public registration (`CUSTOMER`, `RESTAURANT_OWNER`, `DELIVERY_PARTNER`; `ADMIN` blocked)
- `POST /api/auth/login` — Login with email & password; returns `accessToken`, `refreshToken`, `user`, `redirectPath`
- `POST /api/auth/refresh` — Rotate refresh token and issue new access token
- `POST /api/auth/logout` — Revoke access token & refresh tokens

## 2. Users & Addresses (`/api/users`, `/api/addresses`)
- `GET /api/users/profile` — Get current user profile
- `PUT /api/users/profile` — Update name, phone, profile image
- `PUT /api/users/change-password` — Change password with current password check
- `GET /api/addresses` — List saved addresses
- `POST /api/addresses` — Add address
- `PUT /api/addresses/{id}` — Update address
- `DELETE /api/addresses/{id}` — Delete address

## 3. Restaurants & Foods (`/api/restaurants`, `/api/categories`, `/api/foods`)
- `GET /api/restaurants` — Search & filter approved restaurants (`search`, `cuisine`, `minRating`, `openOnly`, `maxDeliveryFee`, `page`, `size`)
- `GET /api/restaurants/{id}` — Restaurant details
- `GET /api/restaurants/{id}/reviews` — Approved restaurant reviews
- `GET /api/restaurants/my-restaurants` — *(RESTAURANT_OWNER)* Owned restaurants
- `POST /api/restaurants` — *(RESTAURANT_OWNER)* Create restaurant
- `PUT /api/restaurants/{id}` — *(Owner/Admin)* Update restaurant
- `PATCH /api/restaurants/{id}/availability` — *(Owner)* Toggle open/closed
- `GET /api/restaurants/{id}/dashboard` — *(Owner)* Orders & revenue stats
- `GET /api/restaurants/{id}/orders` — *(Owner)* Restaurant orders
- `GET /api/categories` — List active categories
- `POST /api/categories` — *(Owner/Admin)* Create category
- `GET /api/foods` — Search/filter food items
- `GET /api/foods/{id}` — Food item details
- `POST /api/foods`, `PUT /api/foods/{id}`, `PATCH /api/foods/{id}/availability`, `DELETE /api/foods/{id}` — *(Owner/Admin)* Food CRUD

## 4. Cart & Orders (`/api/cart`, `/api/orders`)
- `GET /api/cart` — Get current customer's cart with server-calculated subtotal, tax, delivery fee, discount, total
- `POST /api/cart/items` — Add item (enforces single-restaurant cart unless `clearExistingCart=true`)
- `PUT /api/cart/items/{id}` — Update item quantity
- `DELETE /api/cart/items/{id}` — Remove item
- `POST /api/cart/coupon` / `DELETE /api/cart/coupon` — Apply/remove coupon
- `DELETE /api/cart` — Clear cart
- `POST /api/orders` — Place order (`addressId`, `paymentMethod`, `couponCode`, `specialInstructions`)
- `GET /api/orders/my-orders` — Customer order history
- `GET /api/orders/{id}` — Order details (ownership verified)
- `PATCH /api/orders/{id}/status` — *(Owner/Delivery/Admin)* State-machine validated status update
- `POST /api/orders/{id}/cancel` — *(Customer/Admin)* Cancel eligible order

## 5. Payments (`/api/payments`)
- `POST /api/payments/create` — Create Razorpay order for an existing `RAZORPAY` order
- `POST /api/payments/verify` — Verify `HMAC-SHA256` signature on backend and mark payment `COMPLETED`
- `POST /api/payments/failure` — Record payment failure
- `POST /api/payments/{id}/refund` — *(ADMIN)* Process refund
- `GET /api/payments/{id}` — Get payment details

## 6. Delivery Partner (`/api/delivery`)
- `GET /api/delivery/profile`, `PUT /api/delivery/profile`
- `PATCH /api/delivery/availability`
- `GET /api/delivery/assigned`
- `POST /api/delivery/{id}/accept`
- `PATCH /api/delivery/{id}/status` (`OUT_FOR_DELIVERY`, `DELIVERED`)
- `GET /api/delivery/history`

## 7. Reviews, Coupons, Notifications, Complaints, Admin
- `POST /api/reviews`, `PUT /api/reviews/{id}`, `DELETE /api/reviews/{id}`
- `GET /api/coupons/available`, `POST /api/coupons/validate`, `POST /api/coupons` *(ADMIN)*
- `GET /api/notifications`, `GET /api/notifications/unread-count`, `PATCH /api/notifications/{id}/read`, `PATCH /api/notifications/read-all`
- `POST /api/complaints`, `GET /api/complaints/my`, `GET /api/complaints` *(ADMIN)*, `PATCH /api/complaints/{id}` *(ADMIN)*
- `GET /api/admin/dashboard`, `/users`, `/restaurants`, `/delivery-partners`, `/foods`, `/orders`, `/payments`, `/reviews`, `/reports`
