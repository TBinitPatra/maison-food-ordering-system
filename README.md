
# Maison Food Ordering System

A full-stack food ordering application built using Java, Spring Boot, HTML, CSS, and JavaScript. The application follows a separated frontend and backend architecture, with the frontend communicating with the backend through REST APIs.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Application Architecture](#application-architecture)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Running the Application](#running-the-application)
- [Application Workflow](#application-workflow)
- [Database Configuration](#database-configuration)
- [Frontend and Backend Communication](#frontend-and-backend-communication)
- [Troubleshooting](#troubleshooting)
- [Future Improvements](#future-improvements)
- [License](#license)

---

## Overview

Maison Food Ordering System is a full-stack application designed to demonstrate a food ordering workflow.

The frontend provides the user interface for browsing food items, managing a shopping cart, and placing orders. The backend is developed using Spring Boot and exposes REST APIs to process application requests and manage data persistence.

The application uses Spring Data JPA and Hibernate for database interaction.

## Features

The existing project documentation describes the following functionality:

- Browse available food items.
- Add food items to the shopping cart.
- Update item quantities.
- Remove items from the cart.
- Place food orders through checkout.
- Process orders containing multiple items.
- Display order details and receipts.
- Login functionality and administrative screens.

> Note: Retain only features that are implemented and working in the current source code.

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 25 |
| Backend Framework | Spring Boot 3.5.16 |
| API Architecture | REST APIs |
| ORM | Hibernate |
| Persistence | Spring Data JPA |
| Database | H2 (documented default) |
| Additional Database Driver | MySQL Connector/J |
| Frontend | HTML5, CSS3, JavaScript |
| Build Tool | Apache Maven |
| IDE | IntelliJ IDEA / Visual Studio Code |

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
             REST API
                |
                v
         Spring Boot Backend
                |
                v
           Controller
                |
                v
             Service
                |
                v
           Repository
                |
                v
        Spring Data JPA
                |
                v
             Database
```

The diagram represents the intended layered architecture. Keep each layer only if it exists in the implemented backend.

## Project Structure

```text
maison-food-ordering-system/
│
├── food-ordering-app/
│   │
│   ├── backend/
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── com/example/foodordering/
│   │   │       │
│   │   │       └── resources/
│   │   │           └── application.properties
│   │   │
│   │   └── pom.xml
│   │
│   └── frontend/
│       ├── index.html
│       ├── css/
│       ├── js/
│       └── images/
│
├── .gitignore
└── README.md
```

This is a high-level representation. Update individual directory names to match the actual repository.

## Prerequisites

Make sure the following tools are installed:

- JDK 25
- Apache Maven 3.8+
- Visual Studio Code or IntelliJ IDEA
- Visual Studio Code Live Server extension
- Modern web browser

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

### 2. Navigate to the Project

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

Run the following Maven command:

```bash
mvn clean spring-boot:run
```

Once the application starts successfully, the backend will be available at:

```text
http://localhost:8080
```

Documented API base URL:

```text
http://localhost:8080/api
```

### 2. Start the Frontend

Open another terminal and navigate to:

```bash
cd food-ordering-app/frontend
```

Using Visual Studio Code:

1. Open `index.html`.
2. Right-click the file.
3. Select **Open with Live Server**.
4. Open the URL provided by Live Server.

Default frontend URL:

```text
http://localhost:5500
```

Keep both frontend and backend running while using the application.

## Application Workflow

The documented food ordering workflow:

1. **Browse Menu:** View available food items.
2. **Add to Cart:** Select food items and add them to the cart.
3. **Manage Cart:** Update quantities or remove items.
4. **Checkout:** Submit the selected items.
5. **Order Processing:** Backend processes the order.
6. **Order Receipt:** Display order information and total amount.

The existing documentation describes the cart as being maintained in browser memory and cleared after successful order confirmation.

## Database Configuration

The project documentation describes H2 as the default file-based database.

Database configuration is maintained in:

```text
food-ordering-app/backend/src/main/resources/application.properties
```

The backend also includes the MySQL Connector/J dependency.

**Important:** Having the MySQL dependency in `pom.xml` does not mean MySQL is the active database. The active database depends on the datasource configuration in `application.properties`.

Check the following properties before changing the database:

- Datasource URL
- Database driver
- Database username
- Database password

## Frontend and Backend Communication

The frontend communicates with the Spring Boot backend using REST APIs.

| Component | URL |
|---|---|
| Frontend | http://localhost:5500 |
| Backend | http://localhost:8080 |
| API Base URL | http://localhost:8080/api |

Cross-Origin Resource Sharing (CORS) is configured in `WebConfig.java`.

The existing documentation lists these allowed origins:

```text
http://localhost:5500
http://127.0.0.1:5500
```

If the frontend runs on another port, update the backend CORS configuration accordingly.

## Troubleshooting

| Problem | Solution |
|---|---|
| Java command not recognized | Configure JDK 25 and JAVA_HOME. |
| Maven command not recognized | Install Maven and configure its PATH. |
| Backend fails to start | Check application logs, Java version, and database configuration. |
| Frontend cannot communicate with backend | Check backend availability and CORS configuration. |
| Database connection error | Verify datasource properties. |
| Frontend does not load correctly | Verify the Live Server URL and browser console. |

**Important:** Always run the frontend through Live Server instead of directly opening the HTML file using the `file://` protocol.

## Future Improvements

Potential enhancements:

- Document REST APIs with request and response examples.
- Add database entity relationship diagrams.
- Add automated backend testing.
- Add frontend integration testing.
- Add application screenshots.
- Provide deployment instructions.

These are potential improvements, not claims about existing functionality.

## License

No explicit open-source license is specified in this README. Add a LICENSE file if you intend to grant others permission to use, modify, and distribute the project.

---

**Developed using Java 25, Spring Boot, HTML, CSS, and JavaScript.**
