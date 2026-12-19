# Instant_Foods – Real-Time Food Ordering & Delivery Platform

## 1. Project Introduction
**Instant_Foods** is a full-stack, production-style online food ordering and delivery platform built with **Java 17, Spring Boot 3, Hibernate ORM, MySQL 8, WebSockets (STOMP + SockJS), and React.js**. It connects **Customers**, **Restaurant Owners**, **Delivery Partners**, and **Platform Administrators** with real-time order lifecycle tracking, role-based JWT security, server-verified Razorpay payments, and persistent notifications.

---

## 2. Features
- **Customer Portal**: Restaurant discovery with search, cuisine, rating, open-status, and delivery-fee filters; veg/non-veg food browsing; single-restaurant shopping cart with coupon support; COD & Razorpay test-mode checkout; real-time order tracking; saved addresses; order history; verified reviews & ratings; support tickets.
- **Restaurant Owner Portal**: Multi-restaurant management; live incoming orders via STOMP WebSocket; accept/reject/prepare/ready status workflow; full Food & Category CRUD with image upload; revenue & popular-item analytics.
- **Delivery Partner Portal**: Availability toggle; real-time delivery assignment alerts; accept, pickup, and deliver workflow; COD payment collection; delivery history & earnings tracking.
- **Admin Portal**: Platform analytics with Recharts; user activation/deactivation; restaurant approval workflow; delivery partner verification; manual delivery assignment; coupon management; payment monitoring & refunds; review moderation; complaint resolution; CSV report export.

---

## 3. Technology Stack
- **Backend**: Java 17, Spring Boot 3.3.5, Spring MVC, Spring Data JPA, Hibernate ORM, Spring Security, JJWT 0.12.6, Spring WebSocket (STOMP + SockJS), Bean Validation, Lombok, Springdoc OpenAPI.
- **Database**: MySQL 8 (`instant_foods_db`), H2 (for automated tests).
- **Frontend**: React 18, Vite, Bootstrap 5, Axios, React Router DOM 6, React Icons, `@stomp/stompjs`, `sockjs-client`, React Toastify, Recharts.
- **Testing**: JUnit 5, Mockito, Spring Boot Test, MockMvc, Postman.

---

## 4. System Architecture
Instant_Foods follows a layered architecture:
`React Frontend (REST + STOMP)` → `Spring Security JWT Filter` → `Controllers` → `Services (@Transactional)` → `Repositories (Spring Data JPA)` → `Hibernate ORM` → `MySQL 8`.

See [SYSTEM_ARCHITECTURE.md](docs/SYSTEM_ARCHITECTURE.md) for detailed component and real-time messaging diagrams.

---

## 5. Folder Structure
```text
JAVA_INSTANT_FOODS/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/instantfoods/
│       │   ├── config/        # SecurityConfig, WebConfig, OpenApiConfig, DataInitializer
│       │   ├── controller/    # REST API Controllers
│       │   ├── dto/           # Request & Response DTOs with Bean Validation
│       │   ├── entity/        # JPA / Hibernate Entities
│       │   ├── enums/         # Role, OrderStatus, PaymentStatus, DeliveryStatus, etc.
│       │   ├── exception/     # GlobalExceptionHandler & custom exceptions
│       │   ├── repository/    # Spring Data JPA repositories
│       │   ├── security/      # JwtTokenProvider, JwtAuthenticationFilter, UserDetails
│       │   ├── service/       # Service interfaces & implementations
│       │   ├── util/          # OrderStateMachine, DtoMapper, HashUtil
│       │   └── websocket/     # WebSocketConfig & WebSocketAuthChannelInterceptor
│       ├── main/resources/    # application.properties, dev & prod profiles
│       └── test/java/         # JUnit 5, Mockito, and MockMvc integration tests
├── database/
│   ├── schema.sql             # MySQL 8 DDL schema
│   └── seed_data.sql          # Sample development data
├── docs/
│   ├── API_DOCUMENTATION.md
│   ├── DATABASE_SCHEMA.md
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── TESTING_GUIDE.md
│   └── Instant_Foods_Postman_Collection.json
├── frontend/
│   ├── public/_redirects      # Render SPA fallback
│   ├── .env.example
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── components/        # Reusable UI components
│       ├── contexts/          # AuthContext, CartContext
│       ├── hooks/             # useWebSocket, useDebounce
│       ├── pages/             # customer/, restaurant/, delivery/, admin/
│       ├── routes/            # AppRoutes, ProtectedRoute
│       ├── services/          # Axios API clients & STOMP client
│       └── styles/            # Orange/White/Charcoal theme.css
├── render.yaml
└── README.md
```

---

## 6. Database Design
The MySQL 8 database `instant_foods_db` includes 18 normalized tables with foreign keys, unique constraints, indexes, `BigDecimal(10,2)` monetary columns, and audit timestamps (`created_at`, `updated_at`). See [DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md).

---

## 7. Hibernate Relationships
- `User` 1 ↔ N `Address`
- `User` 1 ↔ 1 `Cart`
- `Cart` 1 ↔ N `CartItem`
- `User` 1 ↔ N `Restaurant`
- `Restaurant` 1 ↔ N `FoodCategory`, `FoodItem`, `Orders`, `Review`
- `FoodCategory` 1 ↔ N `FoodItem`
- `Orders` 1 ↔ N `OrderItem`
- `Orders` 1 ↔ 1 `Payment` & `Delivery`
- `DeliveryPartner` 1 ↔ N `Delivery`

---

## 8. Backend Installation
```bash
cd backend
mvn clean install -DskipTests
```

---

## 9. Frontend Installation
```bash
cd frontend
cp .env.example .env
npm install
```

---

## 10. MySQL Configuration
1. Start MySQL 8 server.
2. Run the schema and optional sample data scripts:
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed_data.sql
```
*(In `dev` profile, `DataInitializer` also seeds sample data automatically if the `restaurants` table is empty.)*

---

## 11. Environment Variables
### Backend
| Variable | Description | Default / Example |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Active profile (`dev` or `prod`) | `dev` |
| `DB_URL` | JDBC MySQL URL | `jdbc:mysql://localhost:3306/instant_foods_db` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(required)* |
| `JWT_SECRET` | HS256 secret (min 32 bytes) | *(set in production)* |
| `ADMIN_EMAIL` | Initial admin email | `admin@instantfoods.com` |
| `ADMIN_PASSWORD` | Initial admin password | *(set to create admin)* |
| `RAZORPAY_KEY_ID` | Razorpay Test Key ID | `rzp_test_...` |
| `RAZORPAY_KEY_SECRET` | Razorpay Test Key Secret | *(from Razorpay Dashboard)* |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend URLs | `http://localhost:5173` |

### Frontend (`frontend/.env`)
| Variable | Description | Example |
|---|---|---|
| `VITE_API_BASE_URL` | Backend base URL | `http://localhost:8080` |
| `VITE_WS_URL` | WebSocket endpoint | `http://localhost:8080/ws` |
| `VITE_RAZORPAY_KEY_ID` | Razorpay public test key | `rzp_test_...` |

---

## 12. Running the Application
### Backend
```bash
cd backend
# Set DB_PASSWORD and ADMIN_PASSWORD in your environment
mvn spring-boot:run
```
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Frontend
```bash
cd frontend
npm run dev
```
App URL: `http://localhost:5173`

---

## 13. API Documentation
Full endpoint reference is in [API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md) and interactive Swagger UI at `/swagger-ui.html`.

---

## 14. Authentication Details
- **JWT Access Tokens** (Bearer) + **Refresh Tokens** persisted in `refresh_tokens`.
- **Logout Revocation**: Access token SHA-256 hashes are stored in `revoked_tokens` and checked on every HTTP and WebSocket request.
- **Public Registration** only allows `CUSTOMER`, `RESTAURANT_OWNER`, and `DELIVERY_PARTNER`. `ADMIN` is initialized securely via `ADMIN_EMAIL` / `ADMIN_PASSWORD`.

---

## 15. WebSocket Documentation
- Endpoint: `/ws` (SockJS + STOMP), authenticated via `Authorization: Bearer <token>` on `CONNECT`.
- Topics (ownership-verified on `SUBSCRIBE`):
  - `/topic/orders/{orderId}`
  - `/topic/restaurants/{restaurantId}/orders`
  - `/topic/customers/{customerId}/notifications`
  - `/topic/delivery/{partnerId}/updates`

---

## 16. Payment Integration Setup
1. Supports **Cash on Delivery (COD)** and **Razorpay Test Mode**.
2. Set `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET` from your Razorpay Test Dashboard.
3. Payment signatures (`HMAC-SHA256(razorpayOrderId + "|" + razorpayPaymentId, secret)`) are verified strictly on the backend.

---

## 17. Testing Instructions
```bash
cd backend
mvn test
```
See [TESTING_GUIDE.md](docs/TESTING_GUIDE.md) and import `docs/Instant_Foods_Postman_Collection.json` into Postman.

---

## 18. Deployment Instructions (Render)
1. Provision a managed **External MySQL 8** database (e.g., Aiven, Railway, PlanetScale/MySQL, AWS RDS) — Render does not provide local MySQL.
2. Run `database/schema.sql` against the external MySQL instance.
3. Use `render.yaml` Blueprint or create:
   - **Web Service (Docker)** pointing to `backend/Dockerfile`, with `SPRING_PROFILES_ACTIVE=prod` and all environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`, `CORS_ALLOWED_ORIGINS`, `RAZORPAY_*`).
   - **Static Site** pointing to `frontend/`, build command `npm install && npm run build`, publish directory `dist`, rewrite `/* -> /index.html`, and `VITE_API_BASE_URL` / `VITE_WS_URL` set to the deployed backend URL.

---

## 19. Screenshots Section
- **Customer Storefront**: Orange & Charcoal hero banner, category chips, popular restaurants, and veg/non-veg food cards.
- **Live Order Tracking**: Real-time 6-step progress tracker powered by STOMP WebSockets.
- **Restaurant Owner Dashboard**: Real-time incoming order cards with Accept / Reject / Preparing / Ready controls.
- **Delivery Partner Dashboard**: Availability toggle, pickup/dropoff details, and earnings tracker.
- **Admin Analytics Dashboard**: Recharts daily order bar charts, monthly revenue area charts, and approval queues.
