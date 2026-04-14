# Appliance Store

A web application for a home appliance store. 

## Stack

* **Java 17** + **Spring Boot 3.2** (Web, Data JPA, Security)
* **Database**: PostgreSQL (primary) / H2 (for tests or local dev)
* **Frontend**: Server-side rendering with **Thymeleaf**, HTML/CSS
* **Auth**: **JWT** tokens
* Build Tool: **Maven**
* Misc: Lombok

## Features

The application implements a full e-commerce flow with separate roles for **Customers** and **Staff/Admins**.

### Customer Flow:
* **Catalog**: Browse products, use filtering, sorting, and pagination.
* **Favorites**: Save specific products to a personal wishlist.
* **Shopping Cart**: Add/remove items, adjust quantities before buying.
* **Checkout & Vouchers**: Finalize purchases using cart items. Supports applying promo codes (vouchers) for discounts.
* **Order History**: View all past orders and their detailed statuses in the user profile.
* **Account**: Registration and login. Authentication is based on JWT tokens instead of classic JSESSIONID.

### Admin/Staff Flow:
* **Product Management**: Full CRUD for catalogue items. Add new products, update prices, change descriptions, or delete items.
* **Voucher Management**: Create and manage discount codes for customers to use.
* **Order Management**: View incoming orders from all users and update their delivery/payment statuses.

### Global:
* **Internationalization (i18n)**: Fully bilingual interface (English / Ukrainian). Users can switch languages dynamically without losing their session context, utilizing a `?lang=XX` parameter.

## How to run

1. Make sure you have **Java 17** and **Maven** installed.
2. Prepare a local **PostgreSQL** instance. 
3. Configure your database credentials in `src/main/resources/application.properties`. You can either edit the file directly or use environment variables (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS`, etc.). If you don't override them, the app will try to connect using default properties.
4. Also make sure to set the custom JWT variables (e.g. `JWT_SECRET`, `JWT_EXPIRATION`), or fall back to the defaults in properties.
5. Build the project:
   ```bash
   mvn clean install
   ```
6. Start the server:
   ```bash
   mvn spring-boot:run
   ```

By default, the app will spin up at `http://localhost:8080`.
