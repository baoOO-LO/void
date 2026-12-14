# Source learning guide

- `index.html` points Vite to `src/main.js`.
- `src/styles.css` contains the CSS moved from the supplied HTML source.
- `seed()` in `src/main.js` defines demo users and starting business records. The `balances` object is keyed by customer ID.
- `save()` writes the simulated app state to `sessionStorage`. The migration block upgrades an older single `balance` value to the new per-customer `balances` shape.
- `src/domain.js` contains testable rules: withdrawal validation, gateway outcomes, status query results, duplicate active policies, and payout failure escalation.
- `sendAttempt`, `disburse`, `retry`, and `checkStatus` implement the simulated payout lifecycle.
- `completePayout()` is the one shared success path for a direct payment and a successful timeout status check. It updates the customer wallet, transaction, notification, bank record, and audit log together.
- `newGatewayReference()` creates the demo payment reference used by payment and status-query success.
- `withdraw` and `purchase` update the current customer's demo balance and transaction history.
- `runRecon()` compares successful payment references and amounts with `bankRecords`.
- `p...()` functions generate page markup; `render()` selects a page from the hash route and manages the Chart.js lifecycle.
- Delegated click, submit, and change listeners connect buttons/forms to these functions.
- `src/domain.test.js` tests rules without rendering the browser UI.

Roles and sessionStorage are for demonstration. They are not secure authorization or durable storage.
