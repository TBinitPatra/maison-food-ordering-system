# Food Ordering System

A full-stack Food Ordering System built with **HTML, CSS, JavaScript, and Spring Boot**. The application allows users to browse food items, manage their shopping cart, place orders, and generate order receipts. It also includes login functionality and administrative screens.

The project follows a **separated frontend and backend architecture**, where both applications run independently and communicate through REST APIs.

## Tech Stack

| Layer | Technologies |
|---|---|
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java, Spring Boot |
| API Communication | REST APIs |
| Database | H2 Database (File-Based) |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Development Environment | Visual Studio Code |
| Frontend Server | VS Code Live Server |

## Project Structure

```text
food-ordering-separated/
│
├── frontend/
│   ├── index.html
│   ├── css/
│   │   └── style.css
│   ├── js/
│   │   └── app.js
│   └── images/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/foodordering/
│   │       │       ├── controller/
│   │       │       │   └── ApiController.java
│   │       │       ├── config/
│   │       │       │   └── WebConfig.java
│   │       │       └── model/
│   │       └── resources/
│   │           └── application.properties
│   │
│   └── pom.xml
│
└── README.md
```

## Prerequisites

Make sure the following software is installed on your system:

- **JDK 17 or later**
- **Apache Maven 3.8 or later**
- **Visual Studio Code**
- **VS Code Live Server Extension** (by Ritwick Dey)
- A modern web browser (Chrome, Firefox, Edge, etc.)

> **Note:** Node.js, npm, React, Vite, and Python are not required for this project.

## Getting Started

Follow these steps to set up and run the application locally.

### 1. Clone the Repository

```bash
git clone <your-repository-url>
```

Navigate to the project directory:

```bash
cd food-ordering-separated
```

### 2. Open the Project in VS Code

```bash
code .
```

Alternatively, open the project folder manually in Visual Studio Code.

## Running the Frontend

The frontend uses plain HTML, CSS, and JavaScript. It runs independently using the VS Code Live Server extension.

**Steps:**

1. Open `frontend/index.html` in VS Code.
2. Install the Live Server extension if it is not already installed.
3. Right-click inside `index.html`.
4. Select **Open with Live Server**.
5. The application will open in your default browser.

**Frontend URL:**

```text
http://localhost:5500
```

The Live Server port is configured through `.vscode/settings.json`.

### Frontend Components

| File | Responsibility |
|---|---|
| `index.html` | Page structure and navigation |
| `css/style.css` | Styling, layout, and responsive design |
| `js/app.js` | Application logic and REST API integration |
| `images/` | Images and other frontend assets |

## Running the Backend

The backend is developed using Spring Boot and runs independently from the frontend.

**Steps:**

1. Open a new terminal in VS Code.
2. Navigate to the backend directory:

```bash
cd backend
```

3. Start the Spring Boot application:

```bash
mvn spring-boot:run
```

4. Wait until Spring Boot successfully starts.

**Backend API Base URL:**

```text
http://localhost:8080/api
```

Keep the backend terminal running while using the application.

### Backend Components

| Component | Responsibility |
|---|---|
| `ApiController.java` | Handles REST API requests, including multi-item checkout |
| `WebConfig.java` | Configures CORS for frontend-backend communication |
| `model/` | Contains JPA entity classes |
| `application.properties` | Database and application configuration |

## Application Workflow

The application supports the following workflow:

1. **Browse Menu:** View the available food items.
2. **Add to Cart:** Add selected food items to the shopping cart.
3. **Manage Cart:** Update item quantities or remove products.
4. **Proceed to Billing:** Submit the complete cart for checkout.
5. **Order Processing:** The backend creates a single order containing all selected items.
6. **Generate Receipt:** Display the order details and combined total.
7. **Order Management:** Access the available order and administrative screens.

### Cart and Checkout Functionality

- Users can add multiple products to the cart.
- Adding a product does not immediately create an order.
- Cart items and quantities can be modified before checkout.
- A single checkout request creates one order containing all cart items.
- The receipt displays individual item details and the combined order total.
- The cart is maintained in browser memory and cleared only after successful order confirmation.

## Database Configuration

The application uses an **H2 file-based database** by default.

Database configuration is maintained in:

```text
backend/src/main/resources/application.properties
```

You can modify this configuration according to your database requirements.

## Frontend and Backend Communication

The frontend communicates with the Spring Boot backend through REST APIs.

| Application | URL |
|---|---|
| Frontend | `http://localhost:5500` |
| Backend | `http://localhost:8080` |
| API Base URL | `http://localhost:8080/api` |

CORS is configured in `WebConfig.java` to allow requests from the Live Server origins:

- `http://localhost:5500`
- `http://127.0.0.1:5500`

## Important Notes

**Always use Live Server to run the frontend.**

Avoid opening `index.html` directly by double-clicking it.

Opening the file directly uses the `file://` protocol, which can cause browser restrictions involving API requests and session cookies.

For proper frontend-backend communication, use:

```text
http://localhost:5500
```

Also, use the same hostname consistently (`localhost`) to avoid session and cookie-related issues.

## Troubleshooting

| Problem | Possible Solution |
|---|---|
| Backend unavailable | Ensure Spring Boot is running on port `8080`. |
| CORS error | Verify that Live Server is running on port `5500` and that the origin is allowed in `WebConfig.java`. |
| Login or session issues | Use the Live Server URL instead of the `file://` URL. |
| Maven command not found | Install Maven and configure its PATH environment variable. |
| Database issues | Verify the database configuration in `application.properties`. |
| Frontend not loading | Check the Live Server extension and browser console for errors. |

## Running Both Applications

You must run the frontend and backend simultaneously.

| Application | Command / Action | Port |
|---|---|---|
| Frontend | Open with Live Server | `5500` |
| Backend | `mvn spring-boot:run` | `8080` |

Keep both development servers running while using the application.

## Verification Status

- JavaScript syntax checked.
- Maven build not verified in the packaging environment.
- Full browser and backend integration testing not performed in the packaging environment.

Run the application locally and verify the complete workflow, including login, menu loading, cart management, checkout, and order receipt generation.

## License

This project is developed for educational and learning purposes.

---

**Developed using Java, Spring Boot, HTML, CSS, and JavaScript.**
