# Maison Food Ordering System

A full-stack food ordering application built using **Java 25, Spring Boot, HTML, CSS, and JavaScript**.

The application follows a separated frontend and backend architecture. The frontend communicates with the Spring Boot backend through REST APIs to manage users, food products, shopping carts, and orders.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Admin Dashboard](#admin-dashboard)
- [Technology Stack](#technology-stack)
- [Application Architecture](#application-architecture)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Running the Application](#running-the-application)
- [Application Workflow](#application-workflow)
- [Database Configuration](#database-configuration)
- [REST API Endpoints](#rest-api-endpoints)
- [Frontend and Backend Communication](#frontend-and-backend-communication)
- [Troubleshooting](#troubleshooting)
- [Future Improvements](#future-improvements)
- [License](#license)

---

## Overview

Maison Food Ordering System is a full-stack application designed to demonstrate a food ordering workflow.

The frontend provides the user interface for browsing food items, managing a shopping cart, registering accounts, and placing orders.

The backend is developed using Spring Boot and exposes REST APIs to handle authentication, product management, order processing, and database operations.

The application uses Spring Data JPA and Hibernate for database interaction and H2 as the default database.

## Features

### Customer Features

- User registration and login.
- Browse available food items.
- View food item details and prices.
- Add food items to the shopping cart.
- Update item quantities.
- Remove items from the cart.
- Place orders containing multiple food items.
- View order details and receipts.
- View personal order history.
- Logout functionality.

### General Features

- Separated frontend and backend architecture.
- REST API communication.
- Session-based authentication.
- Password hashing using BCrypt.
- Role-based access checks for administrative operations.
- Database persistence using Spring Data JPA and Hibernate.
- Responsive frontend interface.

## Admin Dashboard

The application includes an Admin Dashboard for managing food items, viewing registered customers, and handling incoming orders.

Access to administrative functionality is restricted to authenticated users with the `ADMIN` role.

### 1. Dashboard Overview

The dashboard provides an overview of:

- Total number of menu items.
- Total number of registered customers.
- Total number of received orders.

### 2. Food Item Management

Administrators can manage food items through the dashboard.

Available operations:

- Add new food items.
- Edit existing food item details.
- Delete food items.
- View the available food items.

Each food item contains:

- Food name.
- Category.
- Price.
- Description.

### 3. Customer Management

Administrators can view registered customer information, including:

- Customer name.
- Email address.
- Phone number.

The dashboard displays customers separately from administrator accounts.

### 4. Order Management

Administrators can:

- View all customer orders.
- View order IDs.
- View customer information.
- View order totals.
- View current order statuses.
- Update order statuses.

Available order statuses:

| Status | Description |
|---|---|
| `PLACED` | Order has been placed. |
| `PREPARING` | Order is being prepared. |
| `COMPLETED` | Order has been completed. |
| `CANCELLED` | Order has been cancelled. |

### 5. Admin Access

The Admin Dashboard requires an authenticated account with the `ADMIN` role.

Regular customer accounts cannot access administrative operations.

**Note:** Public registration creates accounts with the `CUSTOMER` role. An administrator account must already be provisioned with the `ADMIN` role.

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 25 |
| Backend Framework | Spring Boot 3.5.16 |
| API Architecture | REST APIs |
| ORM | Hibernate |
| Persistence | Spring Data JPA |
| Default Database | H2 (File-Based) |
| Additional Database Driver | MySQL Connector/J |
| Frontend | HTML5, CSS3, JavaScript |
| Authentication | HTTP Session |
| Password Hashing | BCrypt |
| Build Tool | Apache Maven |
| IDE | IntelliJ IDEA / Visual Studio Code |
| Frontend Server | VS Code Live Server |

## Application Architecture

The application follows a separated frontend and backend architecture.

```text
                 User
                   |
                   v
             Frontend UI
          (HTML, CSS, JavaScript)
                   |
                   v
               REST APIs
                   |
                   v
          Spring Boot Backend
                   |
                   v
              Controller
                   |
                   v
          Repository Interfaces
                   |
                   v
            Spring Data JPA
                   |
                   v
              Hibernate
                   |
                   v
               Database
```

The backend uses a controller and repository-based architecture.

- **Controller:** Handles HTTP requests, application operations, and responses.
- **Repository:** Performs database operations through Spring Data JPA.
- **Model:** Represents application entities.
- **Configuration:** Contains application and CORS configuration.

## Project Structure

```text
maison-food-ordering-system/
│
├── .gitignore
├── README.md
│
└── food-ordering-app/
    │
    ├── .vscode/
    │   └── settings.json
    │
    ├── backend/
    │   ├── src/
    │   │   └── main/
    │   │       ├── java/
    │   │       │   └── com/example/foodordering/
    │   │       │       ├── FoodOrderingApplication.java
    │   │       │       │
    │   │       │       ├── config/
    │   │       │       │   └── WebConfig.java
    │   │       │       │
    │   │       │       ├── controller/
    │   │       │       │   └── ApiController.java
    │   │       │       │
    │   │       │       ├── model/
    │   │       │       │   ├── User.java
    │   │       │       │   ├── Product.java
    │   │       │       │   ├── FoodOrder.java
    │   │       │       │   └── OrderItem.java
    │   │       │       │
    │   │       │       └── repository/
    │   │       │           ├── UserRepository.java
    │   │       │           ├── ProductRepository.java
    │   │       │           └── FoodOrderRepository.java
    │   │       │
    │   │       └── resources/
    │   │           └── application.properties
    │   │
    │   └── pom.xml
    │
    └── frontend/
        ├── html/
        │   ├── index.html
        │   └── pages/
        │       ├── admin.html
        │       ├── bill.html
        │       ├── cart.html
        │       ├── login.html
        │       ├── menu.html
        │       ├── orders.html
        │       └── register.html
        │
        ├── css/
        │   ├── style.css
        │   └── pages/
        │       ├── admin.css
        │       ├── auth.css
        │       ├── bill.css
        │       ├── cart.css
        │       ├── home.css
        │       ├── login.css
        │       ├── menu.css
        │       ├── orders.css
        │       └── register.css
        │
        └── js/
            ├── common.js
            └── pages/
                ├── admin.js
                ├── auth.js
                ├── bill.js
                ├── cart.js
                ├── home.js
                ├── login.js
                ├── menu.js
                ├── orders.js
                └── register.js
```

## Prerequisites

Make sure the following tools are installed:

- JDK 25.
- Apache Maven 3.8 or later.
- Visual Studio Code or IntelliJ IDEA.
- Visual Studio Code Live Server extension.
- A modern web browser.

Verify Java and Maven installations:

```bash
java -version
mvn -version
```

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/TBinitPatra/maison-food-ordering-system.git
```

### 2. Navigate to the Repository

```bash
cd maison-food-ordering-system
```

### 3. Open the Project

```bash
code .
```

Alternatively, open the cloned directory directly in IntelliJ IDEA.

## Running the Application

The frontend and backend run independently.

### 1. Start the Backend

Navigate to the backend directory:

```bash
cd food-ordering-app/backend
```

Run the Spring Boot application:

```bash
mvn clean spring-boot:run
```

Once the application starts successfully, the backend will be available at:

```text
http://localhost:8080
```

API base URL:

```text
http://localhost:8080/api
```

### 2. Start the Frontend

Open another terminal or VS Code window.

Navigate to the frontend directory:

```bash
cd food-ordering-app/frontend
```

Then:

1. Open `html/index.html` in Visual Studio Code.
2. Right-click the file.
3. Select **Open with Live Server**.
4. Open the URL provided by Live Server.

The configured frontend port is `5500`.

Default frontend URL:

```text
http://localhost:5500
```

Keep both frontend and backend running while using the application.

## Application Workflow

### Customer Workflow

1. **Registration:** Create a customer account.
2. **Login:** Sign in using registered credentials.
3. **Browse Menu:** View available food items.
4. **Add to Cart:** Select food items and add them to the shopping cart.
5. **Manage Cart:** Update quantities or remove items.
6. **Checkout:** Submit the selected food items.
7. **Order Processing:** The backend creates an order containing the selected items.
8. **Order Receipt:** View order details and the combined total.
9. **Order History:** View previously placed orders.

### Cart and Checkout

- Users can add multiple products to the cart.
- Cart items and quantities can be modified before checkout.
- Cart data is maintained using browser `localStorage`.
- A single checkout request creates one order containing all selected items.
- The backend retrieves product details and calculates the order total.
- The cart is cleared after successful order confirmation.

### Admin Workflow

1. Sign in using an account with the `ADMIN` role.
2. Open the Admin Dashboard.
3. View dashboard statistics.
4. Add, edit, or delete food items.
5. View registered customers.
6. View all customer orders.
7. Update order statuses.

## Database Configuration

The application uses an **H2 file-based database** by default.

Database configuration is maintained in:

```text
food-ordering-app/backend/src/main/resources/application.properties
```

Current H2 configuration:

```properties
spring.datasource.url=jdbc:h2:file:./data/fooddb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

The H2 database console is available at:

```text
http://localhost:8080/h2-console
```

The project also includes the MySQL Connector/J dependency.

To use MySQL instead, update the datasource configuration in `application.properties` and configure the required database credentials.

**Important:** Having the MySQL dependency in `pom.xml` does not mean MySQL is the active database. H2 is the currently configured default database.

## REST API Endpoints

The backend exposes REST APIs through `ApiController.java`.

Base URL:

```text
http://localhost:8080/api
```

### Authentication APIs

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| GET | `/auth/me` | Retrieve the currently authenticated user |
| POST | `/auth/register` | Register a customer |
| POST | `/auth/login` | Authenticate a user |
| POST | `/auth/logout` | End the current session |

### Product APIs

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| GET | `/products` | Retrieve available food items |

### Order APIs

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| POST | `/orders` | Place a food order |
| GET | `/orders/mine` | Retrieve the current user's orders |
| GET | `/orders/{id}` | Retrieve order details |

### Admin APIs

These endpoints require an authenticated administrator session.

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| GET | `/admin/dashboard` | Retrieve dashboard data |
| POST | `/admin/products` | Add a food item |
| PUT | `/admin/products/{id}` | Update a food item |
| DELETE | `/admin/products/{id}` | Delete a food item |
| PUT | `/admin/orders/{id}/status` | Update an order status |

## Frontend and Backend Communication

The frontend communicates with the Spring Boot backend using REST APIs.

| Component | URL |
|---|---|
| Frontend | `http://localhost:5500` |
| Backend | `http://localhost:8080` |
| API Base URL | `http://localhost:8080/api` |

Cross-Origin Resource Sharing (CORS) is configured in:

```text
food-ordering-app/backend/src/main/java/com/example/foodordering/config/WebConfig.java
```

The configured allowed origins are:

```text
http://localhost:5500
http://127.0.0.1:5500
```

The frontend sends requests with credentials enabled so that the backend can maintain HTTP session authentication.

Use the same hostname consistently when accessing the frontend and backend to avoid session and cookie-related issues.

## Troubleshooting

| Problem | Possible Solution |
|---|---|
| Java command not recognized | Configure JDK 25 and JAVA_HOME. |
| Maven command not recognized | Install Maven and configure its PATH. |
| Backend fails to start | Check application logs, Java version, and database configuration. |
| Frontend cannot communicate with backend | Check backend availability and CORS configuration. |
| Login or session issues | Use Live Server and maintain a consistent hostname. |
| Database connection error | Verify datasource properties. |
| Frontend does not load correctly | Verify the Live Server URL and browser console. |
| Admin access denied | Verify that the signed-in account has the `ADMIN` role. |

**Important:** Always run the frontend through Live Server instead of directly opening the HTML file using the `file://` protocol.

## Future Improvements

Potential enhancements:

- Add server-side validation for product and order data.
- Introduce a dedicated Service layer for business logic.
- Document REST APIs with request and response examples.
- Add database entity relationship diagrams.
- Add automated backend testing.
- Add frontend integration testing.
- Add application screenshots.
- Provide deployment instructions.

These are potential enhancements, not claims about existing functionality.

## License

No explicit open-source license is currently specified.

Add a LICENSE file if you intend to grant others permission to use, modify, and distribute the project.

---

**Developed using Java 25, Spring Boot, Spring Data JPA, Hibernate, HTML, CSS, and JavaScript.**
