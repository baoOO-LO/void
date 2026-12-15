# Front-end / back-end handoff

The assignment-facing `spring-app/` uses Spring MVC controllers and Thymeleaf views. A classroom-only in-memory workflow demonstrates role switching, reinvestment review, notifications, and audit events. The current workflow is not backed by MySQL and does not implement real password authentication or gateway integration.

## Why there is no `/api/*` JSON client

The team contract defines Spring MVC routes that return Thymeleaf views or redirects. It does not define JSON endpoints. The application therefore does not invent a REST API. Controllers submit form actions to the agreed MVC routes and render the agreed views.

## Route handoff

| Page/action | Contract method and path | Contract view / result |
| --- | --- | --- |
| Sign in | GET/POST `/login` | `login` / redirect `/home` |
| Register | GET/POST `/register` | `register` / redirect `/login` |
| Log out | POST `/logout` | redirect to login |
| Home, terms | GET `/home`, GET `/terms` | `home`, `terms` |
| Wallet, transactions | GET `/wallet`, GET `/wallet/transactions` | `wallet-dashboard`, `wallet-transactions` |
| Withdrawal | GET `/wallet/withdrawals/new`, POST `/wallet/withdrawals`, GET `/wallet/withdrawals/{id}` | `withdrawal-form`, redirect, `withdrawal-result` |
| Payouts | GET `/payouts`, POST `/payouts/{id}/disburse`, POST `/payouts/{id}/retry`, GET `/payouts/{id}` | `payout-list`, redirect, `payout-result` |
| Simulator | GET `/simulator`, POST `/simulator/scenario` | `simulator` |
| Reconciliation | GET `/reconciliation`, POST `/reconciliation/runs`, GET `/reconciliation/runs/{runId}` | `reconciliation-console`, redirect, `reconciliation-result` |
| Products and reinvestment | GET `/products`, GET `/reinvest/new?productId=`, POST `/reinvest`, GET `/reinvest/{policyId}` | `product-list`, `reinvest-form`, redirect, `reinvest-confirm` |
| Notifications | GET `/notifications` | `notifications`; delivery is a direct Java service call, not a REST endpoint |
| Compliance and users | GET `/compliance/reports`, GET `/compliance/audit-logs`, GET `/admin/users`; POST `/admin/users/{id}/role` | `compliance-reports`, `audit-logs`, `admin-users` |

## Request fields and server rules

- Withdrawal form fields are exactly `bankAccountId` and `amount`.
- Registration fields remain an owner D open item. Do not infer their contract from a demo form.
- Payout methods take the ID from the URL; there is no `SendPayoutForm`.
- `PaymentService.send` is invoked by `PayoutService`, not directly by the browser or controller.
- The agreed logged-in user is resolved from session key `CURRENT_USER_ID`; final role checks belong in the contract's interceptor and services.
- No full bank account number is sent to the gateway. The gateway receives `BankAccountRef` with an internal ID.
- Open owner decisions in contract section 12 remain open and must be resolved by the group.

The classroom role switch and compliance review are in-memory demonstrations. They do not replace the contract's eventual authentication, authorization, service, or persistence implementation.
