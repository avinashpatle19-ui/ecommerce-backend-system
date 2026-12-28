# E-Commerce Platform (Spring Boot + JWT + MySQL)

A REST backend for an online store: user registration/login with JWT, product catalogue with search and paging,
shopping cart, checkout into orders with safe stock handling, and an admin order workflow.

## Tech stack
Java 21+ · Spring Boot 3.5 · Spring Security (stateless JWT, BCrypt) · Spring Data JPA/Hibernate · MySQL · Maven ·
springdoc Swagger UI · JUnit 5 + Mockito

## Run it
1. Install JDK 21+ and MySQL. Make sure MySQL is running on `localhost:3306`.
2. Set your MySQL credentials (or edit `src/main/resources/application.properties`):
   ```
   DB_USERNAME=root
   DB_PASSWORD=your_password
   ```
   The `ecommerce_db` database is created automatically.
3. Start the app:
   ```
   mvn spring-boot:run
   ```
4. Open Swagger UI: http://localhost:8080/swagger-ui.html

On first start a demo admin and sample products are created:

| Role  | Email            | Password   |
|-------|------------------|------------|
| ADMIN | admin@shop.com   | Admin@123  |

Anyone who registers through `/api/auth/register` becomes a normal `USER`.

## Using JWT in Swagger
Call `POST /api/auth/login`, copy the `token`, click **Authorize** in Swagger UI and paste the token
(without the word "Bearer").

## API overview

| Method | Endpoint | Access | Purpose |
|--------|----------|--------|---------|
| POST | `/api/auth/register` | public | Create account, returns JWT |
| POST | `/api/auth/login` | public | Login, returns JWT |
| GET | `/api/categories` | public | List categories |
| POST/PUT/DELETE | `/api/categories[/{id}]` | ADMIN | Manage categories |
| GET | `/api/products?q=&categoryId=&minPrice=&maxPrice=&page=&size=&sort=price,asc` | public | Search products |
| GET | `/api/products/{id}` | public | Product details |
| POST/PUT/DELETE | `/api/products[/{id}]` | ADMIN | Manage products (delete = soft delete) |
| GET | `/api/cart` | USER | View cart |
| POST | `/api/cart/items` | USER | Add item `{productId, quantity}` |
| PUT/DELETE | `/api/cart/items/{itemId}` | USER | Change quantity / remove item |
| DELETE | `/api/cart` | USER | Empty cart |
| POST | `/api/orders` | USER | Checkout `{shippingAddress}` |
| GET | `/api/orders`, `/api/orders/{id}` | USER | Own order history / details |
| POST | `/api/orders/{id}/cancel` | USER | Cancel (only PLACED/CONFIRMED), stock restored |
| GET | `/api/admin/orders?status=` | ADMIN | All orders |
| PATCH | `/api/admin/orders/{id}/status` | ADMIN | Move order along its lifecycle |

Order lifecycle: `PLACED → CONFIRMED → SHIPPED → DELIVERED`, with `CANCELLED` allowed from PLACED/CONFIRMED.

## Design notes
- **Stateless security:** `JwtAuthFilter` validates the `Authorization: Bearer <token>` header on each request; no sessions.
- **No overselling:** checkout and cancel lock product rows (`PESSIMISTIC_WRITE`) in id order inside one transaction.
- **Price snapshots:** `order_items` stores the product name and unit price at purchase time.
- **Soft delete:** deleting a product sets `active=false`, so old orders stay valid.
- **Validation and errors:** Bean Validation on all requests; `GlobalExceptionHandler` returns consistent JSON errors.
- **Layers:** controller → service → repository, with DTO records so entities never leak to the API.

## Tests
```
mvn test
```
Unit tests cover JWT creation/validation/expiry and the order service (checkout, stock deduction, insufficient stock,
cancel restores stock, invalid status change). They do not need MySQL.

## Project structure
```
src/main/java/com/ecommerce/platform
├── config/        SecurityConfig, OpenApiConfig, DataSeeder
├── security/      JwtService, JwtAuthFilter, CustomUserDetailsService
├── entity/        User, Category, Product, Cart, CartItem, Order, OrderItem
├── repository/    Spring Data JPA repositories
├── dto/           Request/response records
├── service/       Auth, Category, Product, Cart, Order business logic
├── controller/    REST controllers
└── exception/     Custom exceptions + global handler
```

## Ideas to extend
Payment integration (simulated/sandbox), product images upload, refresh tokens, address book, reviews and ratings,
email notifications, Flyway migrations, Testcontainers integration tests.
