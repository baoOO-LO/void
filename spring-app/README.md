# Etiqa eMoney Spring MVC Progress Demo

This is the requirement-facing application. It uses Spring Boot with Spring MVC, Thymeleaf, Bootstrap CSS, JDBC, and the MySQL driver.

## Run

```powershell
mvn -f spring-app/pom.xml spring-boot:run
```

Open `http://localhost:8080`.

> **Classroom workflow:** pages are viewable without password login. The demo role is stored in the session and controls review/admin actions. Role changes, review decisions, notifications, and audit records use in-memory sample data and reset when the app restarts. This is not production authentication or database persistence.

## Implemented for this milestone

- Controller route groups and Thymeleaf pages for the agreed views across M1–M8.
- Shared navigation and Bootstrap styling.
- Session-based demo role switching across Customer, Finance Officer, Compliance Officer, and System Administrator.
- Interactive reinvestment review: submit, approve or reject with a required rejection reason, update status, then show the customer notification and audit event.
- Admin role changes and review actions appear in the in-memory audit trail.

## Not implemented yet

The role selector is not password authentication, and demo role checks are not production authorization. Service/DAO classes, MySQL CRUD, gateway calls, wallet balance deduction, and persistent workflow state remain incomplete. Demo data is not production data. The team contract remains unchanged.
