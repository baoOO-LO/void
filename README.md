# Etiqa eMoney — Spring MVC Progress Demo

The assignment-facing application uses Spring Boot, Spring MVC, and Thymeleaf. The old Vite/JavaScript prototype has been removed so the repository now has one front-end implementation.

## Run

Requires Java 21 and Maven 3.9+.

```powershell
mvn -f spring-app/pom.xml spring-boot:run
```

Open `http://localhost:8080`.

## Current progress

- Eight module controller groups and the agreed Thymeleaf view set use one shared Bootstrap layout.
- Demo roles switch through a session; the reinvestment review demo supports approve/reject, rejection reasons, customer notifications, and an audit trail.
- The demo uses in-memory sample records. The four Maven tests cover view rendering and key role/workflow actions.

## Remaining work

The demo role selector is not credential authentication. Service/DAO integration, MySQL persistence, gateway calls, and wallet balance deduction are not implemented. The team contract remains unchanged; owner-specific open decisions must be resolved by the group.
