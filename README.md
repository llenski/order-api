# Order API — Professional Spring Boot Backend

[![Java CI with Maven](https://github.com/llenski/order-api/actions/workflows/maven.yml/badge.svg)](https://github.com/llenski/order-api/actions/workflows/maven.yml)
![Java 17](https://img.shields.io/badge/Java-17-ED8B00)
![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

Order Management API in Java 17 + Spring Boot 3, built to show how a production-style backend is organised — not just a CRUD.

## Test it in 1 minute

```bash
mvn spring-boot:run
./scripts/demo.sh
```

Seed data is loaded automatically: 3 customers (Ana, Bruno, Carla) and 5 products (Keyboard R$ 250, Mouse R$ 120, Monitor R$ 600, Headset R$ 180, Webcam R$ 350). Or import `order-api.postman_collection.json` into Postman and run the Auth requests first.

### Authentication (JWT)

Every endpoint except `/api/auth/**`, Swagger and the H2 console requires a JWT:

```bash
# Login as the seeded admin (demo only — change in production)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@orderapi.com", "password": "admin123"}'
# -> {"token": "...", "email": "admin@orderapi.com", "role": "ADMIN"}

# Use the token
curl http://localhost:8080/api/orders \
  -H "Authorization: Bearer <token>"
```

Register a new user (role `USER`): `POST /api/auth/register` with `name`, `email` and `password` (min. 8 characters).
Product creation / update / deactivation requires `ADMIN`; orders require any authenticated user.
Set a real secret in production with the `JWT_SECRET` environment variable (min. 32 characters).


## What it does

Customers, products and orders, with real business rules:

- An order validates stock, snapshots the product price at order time, applies a discount and decrements stock — all in one transaction.
- Orders follow a state machine: `CREATED → PAID → SHIPPED → DELIVERED`, or `CANCELLED` (which returns the stock).
- Orders of R$ 500.00 or more get 10% off.
- Products are deactivated, never hard-deleted, so order history is preserved.
- Pagination and filtering on list endpoints; entities never leak to the API (DTOs only).

## Architecture

```
api/            Controllers, request DTOs, global exception handler
application/    Use cases (OrderService, ProductService), response DTOs, mapper
domain/         Entities, state machine, Factory, Strategy, domain exceptions
infrastructure/ JPA repositories, OpenAPI config
```

```
Client -> OrderController -> OrderService -> OrderFactory -> Order / DiscountStrategy
                                  |                |
                                  v                v
                           OrderRepository    ProductRepository (JPA)
```

### SOLID — where each principle lives

| Principle | How it is applied here |
| --- | --- |
| **S**ingle Responsibility | `OrderController` only handles HTTP; `OrderService` only orchestrates the use case; `Order` only holds order rules; `OrderFactory` only assembles a valid order. |
| **O**pen / Closed | New discount rules implement `DiscountStrategy` — the service never changes. New order transitions are added in `OrderStatus.canTransitionTo`. |
| **L**iskov Substitution | `NoDiscountStrategy` and `PercentageDiscountStrategy` are interchangeable wherever a `DiscountStrategy` is expected. |
| **I**nterface Segregation | Small, focused interfaces: `DiscountStrategy` has one method; repositories expose only what each use case needs. |
| **D**ependency Inversion | Services depend on abstractions (`OrderRepository`, `DiscountStrategyFactory`), not on JPA or concrete strategies. |

### Design patterns used

- **Factory** — `OrderFactory` is the only place that assembles a valid `Order`.
- **Strategy** — `DiscountStrategy` (`NoDiscount` / `PercentageDiscount`), chosen by `DiscountStrategyFactory`.
- **Repository** — Spring Data JPA repositories behind the service layer.
- **DTO / Mapper** — `OrderMapper` converts entities to response DTOs; entities never leave the server layer.
- **State Machine** — `OrderStatus.canTransitionTo()` is the single source of truth for legal transitions.
- **Builder-style records** — immutable request/response DTOs as Java records.

### Other practices

- Bean Validation on every request (`@NotBlank`, `@DecimalMin`, `@Email`, …) with a single `GlobalExceptionHandler` returning `400` / `404` / `422` in one consistent shape.
- JPA Auditing (`createdAt` / `updatedAt`) on every entity.
- OpenAPI / Swagger UI via springdoc.
- Tests: unit tests for the discount rules, the state machine and the order factory; integration tests for the controllers with MockMvc, including auth (login, register, unauthenticated access). Coverage report with JaCoCo: run `mvn test` and open `target/site/jacoco/index.html`.
- GitHub Actions CI (`mvn test` on every push to `main`).
- Dockerfile (multi-stage) + `docker-compose.yml` (API + PostgreSQL 16).
- Security: Spring Security (stateless) + JWT, BCrypt passwords, roles `USER` / `ADMIN`.

## Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/customers` | Create a customer (unique email) |
| GET | `/api/products` | List products (paginated) |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Deactivate a product |
| GET | `/api/orders` | List orders (`?status=`, `?customerId=`, `?page=&size=`) |
| GET | `/api/orders/{id}` | Get one order |
| POST | `/api/orders` | Create an order |
| PATCH | `/api/orders/{id}/status` | Change order status |

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Example flow

```bash
# 1. Customer
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"name": "Ana", "email": "ana@example.com"}'
# -> {"id": 1, ...}

# 2. Product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Keyboard", "description": "Mechanical", "price": 250.00, "stock": 10}'
# -> {"id": 1, ...}

# 3. Order (2 keyboards = R$ 500.00, so 10% off -> total R$ 450.00)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "items": [{"productId": 1, "quantity": 2}]}'

# 4. Pay for it
curl -X PATCH http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "PAID"}'
```

Error shape (always the same):

```json
{
  "status": 404,
  "message": "Order not found with id 99",
  "timestamp": "2026-12-07T10:00:00"
}
```

## How to run

Requirements: Java 17+ and Maven. No database setup needed — H2 in-memory is the default.

```bash
mvn test
mvn spring-boot:run
```

API at `http://localhost:8080`, Swagger at `http://localhost:8080/swagger-ui.html`, H2 console at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:orderdb`, user `sa`).

### With Docker + PostgreSQL

```bash
docker compose up --build
```

## Decisions (and trade-offs)

- **H2 by default, Postgres in Docker:** zero setup to run and review; Postgres is one `docker compose up` away, configured through environment variables.
- **No Flyway yet:** `ddl-auto` is fine for a portfolio project; in production the next step would be Flyway migrations.
- **Security is in place, with a demo admin:** the seeded admin (`admin@orderapi.com` / `admin123`) exists only so the API is testable in 1 minute — remove it and set `JWT_SECRET` before any real deployment.
- **Money as `BigDecimal`:** never `double` for money; prices are snapshotted on the order item so later price changes do not rewrite history.

## Author

Leandro Lopes da Silva — Solutions Consultant III in Java
- LinkedIn: https://www.linkedin.com/in/leandro-lenski
- GitHub: https://github.com/llenski
