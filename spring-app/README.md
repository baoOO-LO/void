# Etiqa eMoney Phase 1 Demo

Spring MVC and Thymeleaf provide the pages for M1–M8. Bootstrap and shared CSS provide the layout. Controllers handle form submissions and navigation. `DemoWorkflowStore` keeps the small amount of state needed to demonstrate data flow.

## Run

```powershell
mvn -f spring-app/pom.xml spring-boot:run
```

Open http://localhost:8080. The login page lists the demo accounts. The seeded password is `Password1`.

## Demo flow

A Customer submits a reinvestment request. A Finance Officer approves or rejects it. The Customer can then view the status and notification. For claims, open Track claim status, select Submit Claim, and choose an approved policy. A Finance Officer opens Claim reviews and approves or rejects the claim. Approval creates a pending payout that can be disbursed from Payouts. Other pages demonstrate withdrawals, gateway scenarios, reports and reconciliation using sample data.

Data resets when the application restarts. There is no persistent database or external payment connection in this demo. The team contract remains unchanged.
