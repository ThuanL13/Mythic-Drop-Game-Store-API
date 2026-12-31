# Mythic Drop | Games & Collectibles

**Smoky Ink & Jade** — a full-stack e-commerce capstone for video games, gaming hardware, trading cards, Gundam model kits, and collectibles.

[Frontend repository](https://github.com/ThuanL13/MythicDrop-FrontEnd) · [Backend CI](https://github.com/ThuanL13/Mythic-Drop-Game-Store-API/actions) · [GitHub profile](https://github.com/ThuanL13) · [LinkedIn](https://www.linkedin.com/in/thuan-luu13/)

## About the project

Mythic Drop is a learning project that brings together Java backend development, relational databases, REST APIs, frontend development, authentication, and software testing. The customer can browse themed collections, search for products, register or sign in, update a shipping profile, manage a shopping bag, place an order, and view order history. Administrators can manage products and categories through protected API endpoints.

The storefront uses a dark Smoky Ink & Jade visual style, custom product collections, responsive layouts, live search suggestions, product quick view, a shopping bag drawer, and a developer About Me section.

The application is a local classroom demonstration. Checkout records orders and updates inventory; it does **not** process actual payments.

## Features

Customer experience

Backend behavior

Browse and search inventory

REST endpoints for products and categories, including category, price, and subcategory filters

View product details and quick view

Product records with images, prices, stock, and featured flags

Register and sign in

BCrypt password hashing and JWT authentication

Manage a shipping profile

Authenticated, owner-scoped profile reads and updates

Add items and change quantities

Customer-specific cart with stock and quantity validation

Review checkout and place an order

Transactional checkout, product-row locks, order line items, inventory deduction, and cart clearing

View order history and receipts

Owner-scoped order history endpoints

Admin product and category management

Role-based authorization on POST, PUT, and DELETE operations

Wishlist/favorites, recently viewed products, buy-again, and printable receipts are planned future enhancements, not current capabilities.

## Application screenshots

### Storefront

![Mythic Drop storefront](docs/screenshots/01-storefront.png)

### Product collection and search

![Mythic Drop collection and product search](docs/screenshots/02-collection.png)

### Shopping bag

![Shopping bag with products and totals](docs/screenshots/03-shopping-bag.png)

### Checkout review

![Checkout review showing items and shipping details](docs/screenshots/04-checkout.png)

### Order confirmation and history

![Order history showing a completed demonstration order](docs/screenshots/05-order-history.png)

### About Me

![About the developer](docs/screenshots/06-about-me.png)

## Technology stack

Layer

Technology

Backend

Java 17 target, Spring Boot 4.0.2, Spring MVC

Data access

Spring Data JPA, Hibernate, JdbcTemplate (order history)

Database

MySQL 8, foreign keys, unique constraints, InnoDB

Security

Spring Security, JWT (JJWT), BCrypt

Frontend

HTML, CSS, JavaScript, Bootstrap, Mustache, Axios

API documentation

OpenAPI YAML, Swagger UI, Insomnia

Testing

JUnit, Mockito, Spring Boot integration tests, H2 in-memory database

Build and version control

Maven, GitHub, GitHub Actions, IntelliJ IDEA

The Maven project targets Java 17; the GitHub Actions backend test job uses Java 21.

## Database and inventory

The consolidated initializer lives in [database/mythic_drop_full_database.sql](database/mythic_drop_full_database.sql). It contains the complete seed catalog for a fresh installation.

Category

Seed products

Console Games

63

PC Games

29

Gaming Accessories

45

Handheld Consoles

15

Gunpla Model Kits

30

Pokémon TCG

20

Yu-Gi-Oh! TCG

20

Magic: The Gathering

20

Collectibles

22

**Total**

**264**

The seven tables are `users`, `profiles`, `categories`, `products`, `shopping_cart`, `orders`, and `order_line_items`. The catalog includes 264 distinct product image filenames. Prices and inventory quantities are demonstration seed data; purchases change the available stock.

The schema includes seven foreign key relationships, unique usernames, a unique user/product combination in each shopping cart, and the latest address-column migration. Existing customer data is not required for installation.

### Entity relationship diagram

![Mythic Drop physical database ERD](docs/diagrams/Mythic_Drop_ERD.png)

[Editable ERD source](docs/diagrams/Mythic_Drop_ERD.mmd)

## Backend architecture

The project separates the HTTP, business-logic, and data-access layers. Controllers translate HTTP requests into service calls. Services validate input, enforce business rules, and coordinate repository operations. Repositories access persistent entities using JPA. Order-history queries additionally use JdbcTemplate. Authentication and authorization are implemented using Spring Security and JWT.

```text
Browser / Insomnia
       |
REST controllers <--- Spring Security / JWT
       |
Service classes
       |
JPA repositories / JdbcTemplate
       |
MySQL
```

### Master UML class diagram

![Mythic Drop master UML class diagram](docs/diagrams/Mythic_Drop_Master_UML.png)

[Editable Graphviz source](docs/diagrams/Mythic_Drop_Master_UML.dot) · [UML notes](docs/diagrams/UML_NOTES.md)

Detailed class diagrams:

1.  [Catalog and account models](docs/diagrams/Mythic_Drop_UML_01_Catalog_Account_Model.png)
2.  [Cart and order models](docs/diagrams/Mythic_Drop_UML_02_Cart_Order_Model.png)
3.  [Catalog API](docs/diagrams/Mythic_Drop_UML_03_Catalog_API.png)
4.  [Account and authentication API](docs/diagrams/Mythic_Drop_UML_04_Account_Authentication_API.png)
5.  [Cart and checkout API](docs/diagrams/Mythic_Drop_UML_05_Cart_Checkout_API.png)
6.  [Order history and application support](docs/diagrams/Mythic_Drop_UML_06_Order_History_Support.png)
7.  [Spring Security and JWT](docs/diagrams/Mythic_Drop_UML_07_Security.png)

## Getting started

### Prerequisites

-   IntelliJ IDEA with Maven support.
-   JDK 21 recommended to match CI (the project targets Java 17).
-   MySQL Server 8 and MySQL Workbench.
-   Insomnia for API testing.
-   A web browser.

### 1. Clone both repositories

In IntelliJ, select **Get from Version Control** (or **File → New → Project from Version Control**) and clone the repositories into separate directories:

-   Backend: [https://github.com/ThuanL13/Mythic-Drop-Game-Store-API](https://github.com/ThuanL13/Mythic-Drop-Game-Store-API)
-   Frontend: [https://github.com/ThuanL13/MythicDrop-FrontEnd](https://github.com/ThuanL13/MythicDrop-FrontEnd)

Open the backend as a Maven project and wait for dependencies to load. Select JDK 21 in **File → Project Structure → Project SDK**.

### 2. Initialize MySQL

Open MySQL Workbench and connect to your local MySQL server. Open `database/mythic_drop_full_database.sql`.

Check that the schema name matches the backend configuration:

```sql
CREATE DATABASE mythic_drop_demo
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE mythic_drop_demo;
```

If the script contains `mythic_drop_demo_demo`, correct the schema name in both statements before running it. Stop execution on the first SQL error. Execute the full initializer **only on a new, unused schema**. Do not run the original destructive starter script or the full initializer over an existing database. A working database does not need to be reimported.

Refresh the schema panel and verify:

```sql
USE mythic_drop_demo;
SELECT COUNT(*) AS categories FROM categories;
SELECT COUNT(*) AS products FROM products;
```

Expected fresh seed totals: 9 categories and 264 products. If a separate schema is used, change the backend datasource URL to match.

### 3. Configure the backend

Open `src/main/resources/application.properties` and confirm the expected local JDBC URL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mythic_drop_demo
```

Configure the MySQL username and password for your own local installation. Prefer local run-configuration environment variables, rather than committing secrets:

Environment variable

Value

`SPRING_DATASOURCE_USERNAME`

Your local MySQL username

`SPRING_DATASOURCE_PASSWORD`

Your local MySQL password

`JWT_SECRET`

Your own sufficiently strong Base64-encoded JWT signing secret

In IntelliJ, open **Run → Edit Configurations**, select the Spring Boot run configuration, and set the environment variables there. For a new local JWT signing key, generate a cryptographically secure Base64-encoded random key of at least 64 bytes with a trusted local password/key generator. Avoid sharing or committing it. Do not enable shared run-configuration storage for secrets.

A local classroom configuration is not production-ready. Rotate any real secret or credential previously exposed, and use a restricted database user and HTTPS in a real deployment.

### 4. Start the API

1.  Open `src/main/java/org/yearup/ECommerceApplication.java`.
2.  Click the green Run arrow beside the main method.
3.  Wait for Spring Boot to start on port 8080.
4.  Open [http://localhost:8080/categories](http://localhost:8080/categories) to check the API.
5.  Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) to see Swagger UI.

### 5. Start the frontend

Open the separate frontend repository in IntelliJ. Open its root `index.html` using IntelliJ's browser preview / **Open in Browser** (not a `file://` URL).

The frontend default API URL is `http://localhost:8080` in `js/config.js`. The backend currently permits IntelliJ's local origins `http://localhost:63342` and `http://127.0.0.1:63342`. If you use a different static HTTP server, add its exact origin to your local backend CORS configuration and restart.

### 6. Create a local demonstration account

Register a new customer from the storefront using a unique username and a password of at least eight characters. Sign in, open the profile, and enter fictional shipping details before checkout. Registration creates a normal `ROLE_USER` account and hashes the password automatically.

A clean catalog-only installation has no users. If a local seed includes demonstration accounts, use them only in an isolated classroom database and do not reuse their credentials elsewhere. Administrator privileges are not granted by public registration.

To create a locally controlled administrator for API testing, register a distinct account such as `demo-admin`, then run the following in MySQL Workbench (only on your own local database):

```sql
USE mythic_drop_demo;
UPDATE users SET role = 'ROLE_ADMIN'
WHERE username = 'demo-admin';
```

Sign out and back in to obtain a new token. Do not promote accounts you do not control or expose the local administrator credentials.

## API documentation

The API base URL is `http://localhost:8080`. OpenAPI is available through [Swagger UI](http://localhost:8080/swagger-ui.html) and the [OpenAPI YAML file](openapi.yaml). A runtime copy is also served from `src/main/resources/static/openapi.yaml`.

Method

Endpoint

Access

Typical success

POST

/register

Public

201

POST

/login

Public

200

GET

/categories

Public

200

GET

/categories/{id}

Public

200

GET

/categories/{categoryId}/products

Public

200

POST

/categories

ADMIN

201

PUT

/categories/{id}

ADMIN

200

DELETE

/categories/{id}

ADMIN

204

GET

/products

Public

200

GET

/products/{id}

Public

200

POST

/products

ADMIN

201

PUT

/products/{id}

ADMIN

200

DELETE

/products/{id}

ADMIN

204

GET

/profile

Authenticated

200

PUT

/profile

Authenticated

200

GET

/cart

Authenticated

200

POST

/cart/products/{productId}

Authenticated

201

PUT

/cart/products/{productId}

Authenticated

200

DELETE

/cart

Authenticated

200

POST

/orders

Authenticated

201

GET

/orders

Authenticated

200

GET

/orders/{orderId}

Authenticated owner

200

Product search example: `GET /products?cat=1&minPrice=10&maxPrice=60`. Additional optional filter: `subCategory` (case-insensitive exact match).

### Testing in Insomnia

Create requests using the base URL. For protected endpoints, open the **Auth** tab, choose **Bearer Token**, and paste the token returned by `POST /login`. Do not put real passwords or JWTs in source control or screenshots.

Login request:

```json
{
  "username": "your-local-demo-user",
  "password": "your-local-demo-password"
}
```

After filling the shipping profile on the storefront, a typical test sequence is:

Test

Request

Expected

Public catalog

GET /categories

200; 9 seeded categories

Product details

GET /products/1

200 if seeded product exists

Authentication

POST /login

200; token and user

Current cart

GET /cart

200; customer's cart

Add to cart

POST /cart/products/1

201 if product is in stock

Update quantity

PUT /cart/products/1 with JSON `{"quantity": 2}`

200 if enough stock

Checkout

POST /orders (no request body)

201; generated order ID

Order history

GET /orders

200; customer's orders

Receipt

GET /orders/{orderId}

200; order summary and items

Unauthorized cart

GET /cart without a token

401

Empty checkout

POST /orders with a valid token and empty cart

400

Use a stocked product and a demo customer; checkout changes the local database. Never reuse a token from a screenshot or share one publicly.

## Interesting piece of code: transactional checkout

**Source:** [OrderService.java](src/main/java/org/yearup/service/OrderService.java), method `checkout(int userId)`.

Checkout is particularly interesting because it coordinates multiple tables in a single business operation. Creating an order, saving line items, reducing stock, and clearing the customer's cart must all succeed together. Otherwise, an interrupted checkout could leave an inconsistent order or incorrect stock.

The method is annotated `@Transactional`. It first locks the customer and sorts cart items by product ID using a Java stream, which helps reduce deadlock risk. The following excerpt shows how the product is retrieved under a database write lock and checked before purchase.

```java
Product product = productRepository.findByIdForUpdate(cartItem.getProductId())
        .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found"));

int quantity = cartItem.getQuantity();

if (quantity <= 0) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "Invalid shopping cart quantity");
}
if (quantity > product.getStock()) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "Insufficient stock for " + product.getName());
}
```

The repository uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` on [ProductRepository.findByIdForUpdate](src/main/java/org/yearup/repository/ProductRepository.java). This helps prevent two competing checkouts from deducting the same available units. The service validates shipping and prices, copies the current sales price into each order line, saves the order and line items, deducts the purchased quantity from stock, and clears the authenticated customer's cart.

**Why this matters:** the transaction protects the consistency of the order, inventory, and shopping cart. If an unchecked exception occurs during the transaction, Spring rolls back the database changes. The row locks reduce concurrency risk; they do not guarantee that deadlocks are impossible.

### Testing the behavior

[OrderServiceIntegrationTest.java](src/test/java/org/yearup/service/OrderServiceIntegrationTest.java) contains `checkout_whenCartClearingFails_shouldRollbackAllChanges()`. It creates isolated H2 test data with 50 units in stock and two units in the cart, executes the real cart-clearing operation, then simulates an unexpected exception. The test verifies:

-   Order and line-item counts return to their original values.
-   Inventory returns from 48 units to 50.
-   The original shopping cart still contains both units.

This is an example of checking actual persisted state rather than relying only on an HTTP status or mocked repository call.

## Automated testing and continuous integration

Tests live in [src/test/java/org/yearup](src/test/java/org/yearup). The test suite includes controller, repository, service, security integration, and checkout rollback tests. Tests use an H2 in-memory datasource rather than the working MySQL catalog.

To run tests graphically in IntelliJ:

1.  Open the **Maven** tool window.
2.  Expand the backend project → **Lifecycle**.
3.  Double-click **test**.
4.  Review the test results in the Run window.

The [Backend tests workflow](.github/workflows/tests.yml) runs the Maven test suite on pull requests and pushes to master using Java 21. The [GitHub Actions tab](https://github.com/ThuanL13/Mythic-Drop-Game-Store-API/actions) shows the latest CI results.

The last inspected master commit, `5b0af52`, had a successful [backend test run](https://github.com/ThuanL13/Mythic-Drop-Game-Store-API/actions/runs/52932039079). This is a CI result, not a claim that every frontend workflow or MySQL concurrency case is covered.

## Security and development scope

-   Public product/category reads; administrator-only product/category writes.
-   BCrypt password hashing; JWT bearer-token authentication.
-   Authentication derives the customer identity from the token rather than trusting a supplied user ID.
-   Profile, cart, and order history operations are scoped to the authenticated customer.
-   Checkout validates quantities, stock and shipping data; uses transactional writes.
-   Local demonstration only; no real payment processing.
-   Do not add real database credentials, signing keys, tokens, or private customer information to this public repository.

## Future improvements

-   Wishlist and favorites.
-   Recently viewed products.
-   Buy-again and printable receipts.
-   Additional end-to-end and real-MySQL concurrency tests.
-   Production-grade secrets, deployment configuration and payment integration.

## About the developer

**Thuan Luu** — beginner software developer learning Java application development, REST APIs, databases, frontend integration, and software testing. Mythic Drop is a capstone focused on applying those skills to a complete e-commerce experience.

-   [GitHub](https://github.com/ThuanL13)
-   [LinkedIn](https://www.linkedin.com/in/thuan-luu13/)
-   [Frontend repository and image-source credits](https://github.com/ThuanL13/MythicDrop-FrontEnd/blob/master/IMAGE_SOURCES.md)

Product names, brands, and images are used for educational demonstration. The app is not affiliated with the represented brands or a commercial store.