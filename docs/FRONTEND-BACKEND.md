# Front-end / back-end handoff

The Vite prototype keeps its demo state in `sessionStorage`; it does not call a server. `src/backend-contract.js` is the single front-end reference to the agreed Spring MVC routes and Thymeleaf view names from `TEAM_CONTRACT.docx` v1.1. The `data-mvc-*` attributes are handoff metadata only and do not submit requests yet.

## Why there is no `/api/*` JSON client

The team contract defines Spring MVC routes that return Thymeleaf views or redirects. It does not define JSON endpoints. This prototype therefore does not invent a REST API. When the back end is integrated, replace the local demo actions with form posts to the exact MVC paths and render the agreed Thymeleaf views.

## Route handoff

| Prototype action/page | Contract method and path | Contract view / result |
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
- Registration fields remain an owner D open item. Do not treat the prototype's current form field names as the agreed Java form contract.
- Payout methods take the ID from the URL; there is no `SendPayoutForm`.
- `PaymentService.send` is invoked by `PayoutService`, not directly by the browser or controller. The browser uses the payout disburse/retry routes only.
- The logged-in user is resolved from session key `CURRENT_USER_ID`; role checks are enforced by `LoginInterceptor` and services.
- No full bank account number is sent to the gateway. The gateway receives `BankAccountRef` with an internal ID.
- Open owner decisions in contract section 12 remain open. This front end does not assign their missing values.

## Prototype gaps corrected against the contract

- A timed-out status query stays `UNKNOWN`, and its payout stays `PENDING`; after three unknown queries the demo stops offering another query and does not allow resend.
- The prototype counts query attempts but does not enforce the contract's 10-second wait between them; that timing belongs in the real gateway integration.
- The daily withdrawal calculation includes both `PENDING` and `SUCCESS` withdrawals.
- Reconciliation now has a distinct result page at the agreed `/reconciliation/runs/{runId}` route shape.

The prototype still simulates authentication, persistence, gateway calls, withdrawals, and reconciliation. The `data-mvc-path`, `data-mvc-action`, and `data-mvc-method` attributes are not security controls and do not replace server-side authorization.
