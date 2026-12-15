# Spring MVC presentation guide

## Short English introduction

“This is an Etiqa eMoney Spring MVC application. Spring controllers handle the routes, and Thymeleaf renders the pages. The demo includes a session role selector and an in-memory reinvestment review workflow.”

“A customer submits a request. A Finance Officer or Compliance Officer approves it or rejects it with a reason. The request status changes, a customer notification is created, and the review is recorded in the audit log.”

“The current data is simulated in memory. We have not connected credential authentication, MySQL, or real payment services yet.”

## Demo order

1. Choose **Customer** through **Switch demo role**.
2. Open **Products**, select a product, and submit the reinvestment request. Show `PENDING_REVIEW`.
3. Switch to **Compliance Officer** or **Finance Officer**. Open **Compliance** and approve a pending request, then reject another with a reason.
4. Return to the customer role. Show updated request statuses and the notifications.
5. Open **Audit Logs** to show who selected a demo role and who made each review decision.
6. Switch to **System Administrator**, change a seeded user's demo role, and show the role-change audit event.

Role changes and workflow records reset when the application restarts. Do not describe the demo role selector as real password login.
