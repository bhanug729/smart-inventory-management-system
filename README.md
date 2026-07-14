# Smart Inventory Management System

A microservices-based inventory and order management system built with **Spring Boot 4**, **Spring Cloud**, and **MySQL**. Products and orders are owned by independent services that discover each other through **Eureka** and communicate synchronously via **OpenFeign**, all fronted by a single **API Gateway**.

This project was built as a portfolio project to demonstrate hands-on microservices architecture skills. It is intentionally scoped to be simple to run, read, and explain end-to-end, not a production system.

## Architecture

```
                           ┌────────────────────┐
                           │    Eureka Server   │
                           │ (Service Registry) │
                           │        :8761       │
                           └──────────▲─────────┘
                                      │ (register/discover)
                                      │
                 ┌────────────────────┼───────────────────┐
                 │                    │                   │
        ┌────────▲───────┐    ┌───────▲─────┐    ┌────────▲────────┐
        │  order-service │◄───│ API Gateway │───►│ product-service │
        │     :8082      │    │    :8080    │    │      :8081      │
        └────▼──────▼────┘    └─────────────┘    └──────▲─────▼────┘
             │      │                                   │     │
             │      │ Feign Client(order → product)     │     │
             │      └───────────────────────────────────┘     │
             │           ┌──────────────────────┐             │
             │           │         MySQL        │             │
             └──────────►│ (inventory_order_db, │◄────────────┘
                         │ inventory_product_db)│
                         └──────────────────────┘
```
> Each service owns its own logical database on a single MySQL instance: `inventory_product_db` and `inventory_order_db`. Both are auto-created on first run.

## Key Features
* **API Gateway Pattern:** Single entry point on `:8080` with path-based routing
* **Service Discovery:** All services register with Eureka and are resolved dynamically
* **Declarative Inter-Service Communication:** `order-service` calls `product-service` via OpenFeign
* **Stock Management:** Validation before order, stock reduced on creation, restored on cancellation
* **Centralized Exception Handling:** Consistent JSON errors via `@RestControllerAdvice`

## Request Flow Example: Placing an Order
1. Client calls `POST /api/orders` through the API Gateway on `:8080`.
2. Gateway resolves `ORDER-SERVICE` via Eureka and routes the request.
3. `order-service` calls `product-service` via Feign to check stock and fetch price.
4. If stock is sufficient, `order-service` calls `product-service` to reduce stock, then saves the order.
5. If the product does not exist or stock is insufficient, a clean JSON error is returned.

## Tech Stack

| Concern | Technology                                     |
|---|------------------------------------------------|
| Language / Runtime | Java 21                                        |
| Framework | Spring Boot 4.0.7                              |
| Microservices | Spring Cloud 2025.1.2 (Oakwood)                |
| Service Discovery | Netflix Eureka                                 |
| API Gateway | Spring Cloud Gateway                           |
| Inter-service calls | OpenFeign (declarative REST client)            |
| Persistence | Spring Data JPA / Hibernate + MySQL 8          |
| Exception Handling | @RestControllerAdvice + GlobalExceptionHandler |
| Logging | Log4j2 with SLF4J bridge                       |


## Project Structure

```
smart-inventory-management-system/
├── eureka-server/     # Service registry (:8761)
├── api-gateway/       # Single entry point, routes by path (:8080)
├── product-service/   # Owns Product/Inventory data (:8081)
├── order-service/     # Owns Order data, calls product-service via Feign (:8082)
└── README.md
```

Each service is a standalone Maven project with a layered structure: `controller -> service -> repository -> entity`, plus `dto`, `exception`, and `client` packages.

## Prerequisites
- Java 21+, Maven 3.8+, MySQL 8+

## How to Run

### 1. Start MySQL
The databases `inventory_product_db` and `inventory_order_db` are auto-created on first run. MySQL runs on `localhost:3306`.

### 2. Start Services in Order
Start each service in a separate terminal and wait for Eureka to be fully up first:

```bash
cd eureka-server   && mvn spring-boot:run
cd api-gateway     && mvn spring-boot:run
cd product-service && mvn spring-boot:run
cd order-service   && mvn spring-boot:run
```

### 3. Confirm Registration
Open `http://localhost:8761` — you should see `API-GATEWAY`, `PRODUCT-SERVICE`, and `ORDER-SERVICE` registered as `UP`.

---

## API Reference

All requests go through the gateway at http://localhost:8080.

### Product Service
| Method | Endpoint                                        | Auth | Description |
|---|-------------------------------------------------|---|---|
| GET | `/api/products`                                 | Public | List all products |
| GET | `/api/products/{id}`                            | Public | Get product by ID |
| POST | `/api/products`                                 | Public | Create product |
| PUT | `/api/products/{id}`                            | Public | Update product |
| DELETE | `/api/products/{id}`                            | Public | Delete product |
| PUT | `/api/products/{id}/stock/decrement?quantity=N` | Internal (called by order-service) | Decrement stock |
| PUT | `/api/products/{id}/stock/increment?quantity=N` | Internal (called by order-service) | Restore stock |

### Order Service
| Method | Endpoint                | Auth | Description |
|---|-------------------------|---|---|
| GET | `/api/orders`        | Public | List all orders |
| GET | `/api/orders/{id}`  | Public | Get order by ID |
| POST | `/api/orders`     | Public | Place an order (validates + reserves stock via Feign) |
| PUT | `/api/orders/{id}/cancel` | Public | Cancel an order and restore stock |

## Possible Future Enhancements
*(not implemented, kept out of scope on purpose)*

* **Security:** Add Spring Security + JWT with API Gateway authentication filter
* **Testing:** Unit & Integration tests for product-service and order-service (WireMock for Feign)
* **Notifications:** Email / Event for order confirmation, cancellation and low-stock alerts