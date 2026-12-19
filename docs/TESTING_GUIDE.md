# Instant_Foods – Testing Guide

## 1. Automated Backend Tests (JUnit 5 + Mockito + MockMvc)
The test suite uses the `test` Spring profile (`application-test.properties`) with H2 in MySQL compatibility mode.

### Test Classes
- `OrderStateMachineTest`: Verifies all valid forward transitions and rejects invalid/backward transitions.
- `CouponServiceImplTest`: Tests percentage discount caps, minimum order thresholds, and per-customer limits.
- `PaymentServiceImplTest`: Tests HMAC-SHA256 Razorpay signature verification and tampered signature rejection.
- `AuthControllerIntegrationTest`: Tests registration, role-based access (`403` for customer on admin routes), `ADMIN` registration block, logout token revocation (`401`), and login.
- `FullPlatformFlowIntegrationTest`: End-to-end MockMvc integration test covering Admin setup → Restaurant creation & approval → Food creation → Cart → Coupon → Order → Razorpay verification → Owner status updates → Delivery partner acceptance & delivery → Verified review & duplicate review rejection.

### Run Tests
```bash
cd backend
mvn test
```

## 2. Frontend Build Verification
```bash
cd frontend
npm install
npm run build
```

## 3. Postman API Testing
Import `docs/Instant_Foods_Postman_Collection.json` into Postman.
Set collection variables:
- `baseUrl`: `http://localhost:8080`
- `token`: populated automatically or after calling Login.
