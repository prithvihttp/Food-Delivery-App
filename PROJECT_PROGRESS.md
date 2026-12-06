# FOODORA Project Progress

## Current phase

Phase 4 commerce implementation and architecture verification; admin, delivery, tracking and external integrations remain open.

## Completed

- Created backend and frontend project boundaries.
- Added PostgreSQL Flyway migration for categories and foods.
- Added a paginated, searchable food REST API.
- Added a responsive FOODORA customer discovery page.
- Added project-scoped Docker Compose infrastructure.
- Added focused backend and frontend tests.
- Fixed silent frontend API failure handling so outages are distinct from an empty menu.
- Added MVC coverage for the food listing and not-found contract.
- Added JWT access-token authentication with BCrypt password hashing.
- Added CUSTOMER, ADMIN, and DELIVERY_BOY role model.
- Added refresh-token rotation with hashed, revocable PostgreSQL refresh tokens.
- Added registration, login, refresh, logout, and authenticated profile endpoints.
- Protected non-public APIs while keeping authentication, health, and food discovery public.
- Added normalized cart, address, order, payment, assignment, location, notification and outbox entities/migrations.
- Added persisted cart operations with server-calculated totals and coupons.
- Added idempotent order creation and lifecycle transition validation.
- Added Razorpay signature-verification service guarded by environment configuration.
- Added centralized validation/error handling and test development accounts.
- Added checkout add-address form, saved-address selection, COD selection, and Online payment choice.
- Address creation and COD order/payment creation runtime-verified against PostgreSQL.

## Audit findings

### Critical

- The requested production workflows do not exist yet: authentication/JWT, checkout/order lifecycle, payment verification, admin controls, delivery assignment/GPS, and WebSocket tracking.
- The infrastructure compose file does not yet include backend/frontend services, secrets management, or authenticated Kafka/Elasticsearch connections.
- Order, payment, delivery, and tracking workflows are not implemented and cannot yet be considered production-ready.

### High

- Role-specific endpoint policies are not yet present because admin and delivery modules are not implemented.
- No customer, restaurant, delivery partner, payment, or order persistence model exists.
- No API-wide error envelope, request validation layer, or integration contract tests exist.
- Frontend currently has one customer discovery screen and no routing, auth state, cart, checkout, or role dashboards.

### Medium

- Frontend dependencies do not yet include the requested routing, query, form, validation, state, or motion libraries.
- The database migration has no indexes for catalog search/filtering beyond unique keys.
- External food image URLs are seed data, not managed media storage.
- The default JWT secret is development-only and must be replaced with `JWT_SECRET` in deployment.

### Low

- The backend test profile uses H2, so PostgreSQL-specific behavior still requires container-backed integration validation.

### Verified

- Java target: 21; Spring Boot: 3.4.4; Maven build configuration is valid.
- React: 19.1; TypeScript: 5.8; Vite: 6.x; frontend tests and production build pass.
- Flyway migration validates successfully against H2.
- Docker Engine 29.1.3 is available; compose syntax and project-scoped resources validate successfully.

## Files created

- `backend/`
- `frontend/`
- `docker-compose.yml`
- `README.md`

## Tests executed

- `mvn test -f backend\pom.xml` — passed (1 test).
- `mvn clean test -f backend\pom.xml` — passed (3 tests).
- `mvn package -DskipTests -f backend\pom.xml` — passed.
- `npm test` — passed (1 test) with Vitest 5.1.1.
- `npm run build` — passed.
- `mvn clean test -f backend\pom.xml` — passed (5 tests) after authorization and pagination fixes.
- Runtime HTTP probes — frontend `200`, backend health `200`, food API `200`.
- `docker compose config` — passed.
- `npm audit --audit-level=high` — passed with 0 vulnerabilities after upgrading Vitest.
- Authentication runtime verification against PostgreSQL — registration `201`, login/refresh successful, logout `204`, authenticated profile returned CUSTOMER, unauthenticated profile rejected.
- Commerce runtime verification against PostgreSQL — `/api/v1/foods` returned 3 items, seeded CUSTOMER/ADMIN login passed, cart returned server-calculated total `80.29`, seeded address list returned 1 address, and `/api/v1/admin/summary` returned PostgreSQL-backed values.
- Delivery lifecycle runtime verification — placed, confirmed, assigned, accepted, picked up, out for delivery and delivered; customer order status returned `DELIVERED`.

## Known issues

- Authentication, checkout, payments, admin, delivery, tracking, and external infrastructure adapters are not implemented yet.
- Food images currently use stable remote image URLs from the seed migration; production media storage will be added with the restaurant/food management phase.
- `npm install` reports 3 transitive audit findings (1 moderate, 2 critical); dependency remediation is pending the security phase.

## Remaining phases

1. Authentication and role authorization.
2. Restaurant, category, and food management.
3. Cart, checkout, orders, and payments.
4. Admin and delivery partner dashboards.
5. WebSocket tracking and GPS authorization.
6. Redis, Kafka, Elasticsearch, deployment, and end-to-end verification.
