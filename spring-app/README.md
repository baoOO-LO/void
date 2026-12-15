# Etiqa eMoney Spring MVC Progress Demo

This is the requirement-facing application. It uses Spring Boot with Spring MVC, Thymeleaf, Bootstrap CSS, JDBC, and the MySQL driver.

## Run

```powershell
mvn -f spring-app/pom.xml spring-boot:run
```

Open `http://localhost:8080`.

> **Classroom workflow:** pages are viewable without password login. The demo role is stored in the session and controls review/admin actions. Role changes, review decisions, notifications, and audit records use in-memory sample data and reset when the app restarts. This is not production authentication or database persistence.

## Classroom workflow coverage

- M1–M8 Thymeleaf pages and in-memory interactions for payouts, wallet activity, withdrawals, reinvestment review, audit/compliance views, role management, gateway scenarios, notifications and reconciliation.
- The app starts at login and accepts seeded in-memory demo credentials. The login and home pages show the test accounts for all four roles; seeded password is `Password1`.
- New registrations create Customer demo accounts with an email and password. Passwords are hashed in memory, and three failed attempts lock a seeded demo account until a System Admin unlocks it.
- Purchase applications do not deduct demo balance until Finance Officer approval; rejection leaves the balance unchanged.
- Payout and withdrawal actions use the selected simulated gateway result. Successful wallet activity updates the balance, transaction list, alerts and audit trail.
- Compliance report and audit filters, user search/role changes, demo account lock/unlock, and reconciliation results are sample-data workflows.

## Demo limitations

This milestone is a classroom demonstration backed by temporary in-memory state. Restarting the app resets the data. Seed credentials are intentionally displayed for testing and must never be reused outside this demo. It does not connect to MySQL, Maybank, Core Insurance System or Etiqa+ App. RM10 withdrawal minimum, RM5,000 daily cap and retry limit are proposed classroom values and should be confirmed by the team. This is not a production backend. The team contract remains unchanged.
