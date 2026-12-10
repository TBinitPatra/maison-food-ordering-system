# Maison Food Ordering System

A full-stack food ordering application built with **Java, Spring Boot, and JavaScript**. It supports customer food ordering and an admin dashboard for managing products and orders.

## Features

### Customer
- User registration and login
- Browse food products
- Add items to cart and place orders
- View order history and order details

### Admin
- Dashboard for products, customers, and orders
- Add, update, and delete food products
- View customer information
- Manage order status

### Backend Validation
- Validates product name and category.
- Ensures product price is at least 1.
- Rejects invalid product data sent directly to REST APIs.

## Tech Stack

| Backend | Frontend | Database |
|---|---|---|
| Java 25 | HTML | H2 |
| Spring Boot 3.5.16 | CSS | MySQL (optional) |
| Spring Data JPA | JavaScript | |
| Hibernate | | |
| Maven | | |

## Project Structure

```text
maison-food-ordering-system/
├── README.md
└── food-ordering-app/
    ├── backend/
    │   ├── src/
    │   └── pom.xml
    └── frontend/
        ├── html/
        ├── css/
        └── js/
```

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/TBinitPatra/maison-food-ordering-system.git
cd maison-food-ordering-system
```

### 2. Run Backend

```bash
cd food-ordering-app/backend
mvn clean spring-boot:run
```

Backend URL: `http://localhost:8080`

### 3. Run Frontend

Open `food-ordering-app/frontend/html/index.html` using VS Code Live Server.

Frontend URL: `http://localhost:5500`

## Main API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register customer |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/logout` | Logout |
| GET | `/api/products` | Get products |
| POST | `/api/orders` | Place order |
| GET | `/api/orders/mine` | View customer orders |
| GET | `/api/admin/dashboard` | Admin dashboard |
| POST | `/api/admin/products` | Add product |
| PUT | `/api/admin/products/{id}` | Update product |
| DELETE | `/api/admin/products/{id}` | Delete product |
| PUT | `/api/admin/orders/{id}/status` | Update order status |

## Database

- H2 file-based database is used by default.
- MySQL configuration is available in `application.properties`.
- H2 Console: `http://localhost:8080/h2-console`

## Notes

- Public registration creates CUSTOMER accounts.
- Admin access requires an ADMIN account.
- Frontend and backend run separately.
- Frontend communicates with the backend through REST APIs.

## Author

**T Binit Patra**

GitHub: [TBinitPatra](https://github.com/TBinitPatra)
