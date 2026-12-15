# NileMart

NileMart is an e-commerce course project for a store in Egypt. The main application is a REST API built with Spring Boot, in [`nile-mart-spring-boot`](nile-mart-spring-boot). Customers browse the catalog, fill a cart, check out and pay; staff process and ship the orders.

The full business rules are in the [project specification](docs/NileMart-Spec.pdf).

## Modules

The repository follows the course step by step. Each folder is a separate project.

| Folder | What it is |
|---|---|
| `mvc-architecture` | Plain Java console app showing the MVC and DAO patterns |
| `nile-mart-core` | Spring Core: dependency injection, configuration and AOP |
| `nile-mart-mvc` | Spring MVC with Thymeleaf pages, packaged as a WAR |
| `nile-mart-spring-boot` | **The main application:** the Spring Boot REST API described below |

## Features

- **Accounts:** register and log in with a JWT, view and update the profile, add delivery addresses
- **Catalog:** products, categories and brands, with paging, sorting and a category filter
- **Cart:** add, change and remove products
- **Shipping:** fee and estimated delivery date for each governorate
- **Orders:** checkout preview, place, track and cancel orders, with 14% VAT and free shipping above a threshold
- **Payments:** cash on delivery, or card through a simulated provider
- **Back office:** warehouse and admin staff process, ship and deliver orders; admins also cancel orders and manage the catalog

## Tech stack

Java 26, Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation), Oracle Database, JJWT, MapStruct, Lombok, springdoc-openapi (Swagger UI) and Maven.

## Getting started

### Requirements

- JDK 26
- Maven
- An Oracle database at `localhost:1521/FREEPDB1` with a `NILEMART` user that can create tables

### Configuration

The settings are in `nile-mart-spring-boot/src/main/resources/application.properties`:

| Settings | Purpose |
|---|---|
| `spring.datasource.*` | Database URL, username and password |
| `jwt.*` | Token secret key, issuer and lifetime (15 minutes) |
| `store.*` | Business values: VAT rate, cart limits, free shipping threshold, cash on delivery limit and fee, maximum addresses |

To use your own database password without editing the file, set the `SPRING_DATASOURCE_PASSWORD` environment variable.

There are two optional profiles: `dev` (port 8080, debug logs) and `prod` (port 7070, error logs only). They only change the port and the log level.

> **Warning:** the tables are dropped, created again and filled from `data.sql` every time the application starts, in every profile. Any data you added is lost.

### Run

From IntelliJ IDEA, run `NileMartSpringBootApplication`. From a terminal:

```shell
cd nile-mart-spring-boot
mvn spring-boot:run "-Dspring-boot.run.main-class=org.route.nilemartspringboot.NileMartSpringBootApplication"
```

Then open:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI document: http://localhost:8080/v3/api-docs

### Sample users

`data.sql` creates these users. They are for local development only, and all have the password `Password1`.

| Email | Role |
|---|---|
| `admin@nilemart.example` | Admin |
| `warehouse@nilemart.example` | Warehouse |
| `ahmed.hassan@example.com` | Customer |
| `mona.ali@example.com` | Customer |
| `omar.khaled@example.com` | Customer (blocked, cannot log in) |

### Tests

```shell
cd nile-mart-spring-boot
mvn test
```

The controller tests start the whole application, so the database must be running. They also recreate its tables.

## Using the API

Log in with `POST /api/v1/auth/login`:

```json
{ "email": "ahmed.hassan@example.com", "password": "Password1" }
```

Send the returned `token` with every protected request, as an `Authorization: Bearer <token>` header. In Swagger UI, paste it into **Authorize**.

### Endpoints

All paths start with `/api/v1`.

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a customer |
| POST | `/auth/login` | Public | Log in and get a token |
| GET | `/products` | Public | List products (`page`, `size`, `sort`, `direction`, `category`) |
| GET | `/products/{id}` | Public | Get a product |
| POST | `/products` | Admin | Add a product |
| GET | `/categories` | Public | List categories |
| GET | `/categories/{slug}` | Public | Get a category by its slug |
| POST | `/categories` | Admin | Add a category |
| DELETE | `/categories/{id}` | Admin | Delete a category |
| GET | `/brands` | Public | List active brands |
| POST | `/brands` | Admin | Add a brand |
| PATCH | `/brands/{id}/status` | Admin | Activate or deactivate a brand |
| GET | `/shipping/quote` | Public | Shipping fee and delivery date (`governorate`, `amount`) |
| GET | `/me` | Customer | Get the profile |
| PATCH | `/me` | Customer | Update the profile |
| POST | `/me/addresses` | Customer | Add a delivery address |
| GET | `/cart` | Customer | Get the cart |
| POST | `/cart/items` | Customer | Add a product to the cart |
| PATCH | `/cart/items/{productId}` | Customer | Change a quantity (0 removes the product) |
| DELETE | `/cart/items/{productId}` | Customer | Remove a product from the cart |
| POST | `/checkout/preview` | Customer | See the order total without placing the order |
| POST | `/orders` | Customer | Place an order |
| GET | `/orders` | Customer | List own orders |
| GET | `/orders/{id}` | Customer | Get an own order |
| POST | `/orders/{id}/cancel` | Customer | Cancel an own order |
| POST | `/orders/{orderId}/payment` | Customer | Pay for an order by card |
| GET | `/orders/{orderId}/payment` | Customer | Get the payment status |
| GET | `/admin/orders` | Admin, Warehouse | List all orders |
| GET | `/admin/orders/{id}` | Admin, Warehouse | Get any order |
| POST | `/admin/orders/{id}/process` | Admin, Warehouse | Start preparing an order |
| POST | `/admin/orders/{id}/ship` | Admin, Warehouse | Ship an order with a tracking number |
| POST | `/admin/orders/{id}/deliver` | Admin, Warehouse | Mark an order as delivered |
| POST | `/admin/orders/{id}/cancel` | Admin | Cancel an order |

### Order lifecycle

```
PENDING_PAYMENT → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
```

Card orders start at `PENDING_PAYMENT` and become `CONFIRMED` once paid. Cash on delivery orders start at `CONFIRMED`. An order can move to `CANCELLED` until it is shipped; customers can cancel only before processing starts.

### Test card tokens

No real payment is made. The `cardToken` sent to the payment endpoint decides the result:

| Token | Result |
|---|---|
| `tok_success` | Paid |
| `tok_declined` | Card declined |
| `tok_insufficient_funds` | Insufficient funds |
| `tok_timeout` | Provider timeout, after 5 seconds |

## Project structure

The code in `nile-mart-spring-boot` is organised by feature. Each feature has only the sub-packages it needs: `controller`, `service`, `repository`, `model`, `dto`, `mapper`, `enums` and `exception`.

```
org.route.nilemartspringboot
├── address     delivery addresses
├── auth        register and log in
├── brand       brands
├── cart        shopping cart
├── category    categories
├── order       checkout, pricing, customer and staff orders
├── payment     payments and the simulated card provider
├── product     products
├── shipping    governorates, shipping zones and quotes
├── user        users and profiles
└── common      security, configuration, properties and error handling
```

A feature uses another feature through its service, never through its repository.
