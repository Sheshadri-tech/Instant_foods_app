# Instant_Foods – System Architecture

## High-Level Architecture
```
[ React 18 SPA (Vite + Bootstrap 5) ]
       |                   ^
       | REST (Axios+JWT)  | STOMP / SockJS WebSockets
       v                   |
[ Spring Security Filter & WebSocket Channel Interceptor ]
       |
[ REST Controllers ]  (Validation & DTO Mapping)
       |
[ Service Layer (@Transactional) ]
   ├── OrderStateMachine (validates lifecycle transitions)
   ├── PaymentService (HMAC-SHA256 Razorpay verification)
   ├── CouponService (server-side discount calculation)
   └── NotificationService (MySQL persistence + SimpMessagingTemplate)
       |
[ Spring Data JPA Repositories (@EntityGraph) ]
       |
[ Hibernate ORM ] ---> [ MySQL 8 (instant_foods_db) ]
```

## Real-Time Order Lifecycle
1. Customer places an order via `POST /api/orders`.
2. `OrderServiceImpl` validates cart items, stock, restaurant status, and calculates authoritative totals using `BigDecimal`.
3. Order and `OrderItem` snapshots are saved in a single `@Transactional` boundary.
4. `NotificationService` persists notifications in MySQL and broadcasts via STOMP to:
   - `/topic/restaurants/{restaurantId}/orders`
   - `/topic/customers/{customerId}/notifications`
   - `/topic/orders/{orderId}`
5. Restaurant owner transitions: `ORDER_CONFIRMED` → `PREPARING` → `READY_FOR_PICKUP` (which auto-assigns an available verified `DeliveryPartner`).
6. Delivery partner accepts and updates: `OUT_FOR_DELIVERY` → `DELIVERED`, updating earnings and COD payment status.
7. Every subscription on `/topic/*` is authorized in `WebSocketAuthChannelInterceptor` by verifying resource ownership against the authenticated JWT principal.
