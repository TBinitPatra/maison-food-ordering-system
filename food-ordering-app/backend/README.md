# Food Ordering System

A runnable educational food-ordering web application based on the modules described in the supplied project report.

## Technology
- Java 17
- Spring Boot 3.3.5
- Spring MVC, Thymeleaf
- Spring Data JPA / Hibernate
- H2 database by default (no database installation required)
- MySQL connector included for optional MySQL use

## Requirements
1. JDK 17 or later
2. Maven 3.8+
3. IntelliJ IDEA, Eclipse, or VS Code (optional)

Check installations:
```bash
java -version
mvn -version
```

## Run in IntelliJ IDEA
1. Extract the ZIP file.
2. Open the `food-ordering-system` folder (the folder containing `pom.xml`) as a Maven project.
3. Wait for Maven dependencies to download.
4. Make sure the project SDK is Java 17.
5. Open `src/main/java/com/example/foodordering/FoodOrderingApplication.java`.
6. Click the green Run icon beside `main()`.

## Run from terminal
Open a terminal in the project folder and execute:
```bash
mvn spring-boot:run
```
Then open: http://localhost:8080

## Demo admin login
- Email: `admin@food.com`
- Password: `admin123`

Register a customer from the Register page, log in, open Menu, and place an order. Admin can add/edit/delete food products and update order statuses.

## Database
The default H2 file database is created automatically in `./data/fooddb`. The H2 console is at:
http://localhost:8080/h2-console

H2 console settings:
- JDBC URL: `jdbc:h2:file:./data/fooddb`
- User: `sa`
- Password: leave blank

### Switch to MySQL (optional)
1. Install and start MySQL.
2. Create the database:
```sql
CREATE DATABASE food_ordering;
```
3. In `src/main/resources/application.properties`, comment out the H2 datasource settings and uncomment the MySQL settings.
4. Replace `YOUR_MYSQL_PASSWORD` with your MySQL password.
5. Restart the app.

## Main URL routes
- `/` Home
- `/register` Customer registration
- `/login` Login
- `/menu` Customer menu
- `/my-orders` Customer order history
- `/admin` Admin dashboard
- `/h2-console` H2 database console

## Important notes
- This is a cleaned-up, modern runnable implementation of the functionality in the report. The PDF's original source uses JSP, Spring MVC, Hibernate, MySQL and Tomcat; this version uses Spring Boot + Thymeleaf and Java 17 so it is simpler to run locally.
- The demo login is for local learning only. For production, add Spring Security, CSRF protection, stronger validation, role-based authorization, and proper deployment configuration.
