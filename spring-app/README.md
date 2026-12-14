# Etiqa eMoney Spring System

This folder starts the final-system codebase using Spring Boot 4.2, Spring MVC, Thymeleaf, JDBC, and MySQL. The existing browser prototype remains at the repository root.

## Environment

- Java 21
- Maven 3.9+
- MySQL 8.0-compatible schema (MySQL 9.1 is installed locally)

Configure the database with environment variables before running:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/etiqa_emoney?serverTimezone=Asia/Kuala_Lumpur'
$env:DB_USERNAME = 'your_user'
$env:DB_PASSWORD = 'your_password'
mvn spring-boot:run
```

The application scaffold does not create or alter tables. `schema.sql` and database-owned entities must follow the agreed team schema and owner B's changes.

## Team contract status

The team contract remains unchanged. This folder is the new Spring implementation; the Vite prototype stays at the repository root for the browser demonstration.

The initial commit contains only the Spring Boot application scaffold. Business modules must use the contract's exact names, routes, roles, statuses, and signatures. The document lists open items for each owner; this scaffold does not invent those decisions. Owners B, C, and D own their modules, interfaces, and schema changes. The user assigned to owner A can fill A's modules only after A's open items are settled with the group.

## Current state

- Spring MVC, Thymeleaf, JDBC, validation, and the MySQL driver are configured.
- No controller, business service, database schema, authentication, or role enforcement has been implemented yet.
- The context test checks that the Spring application can boot; it does not verify business workflows or a live MySQL connection.
