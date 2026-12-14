# Architecture

```mermaid
flowchart TD
  Vite[Vite dev server and build] --> Browser[Browser hash router and page templates]
  Browser --> Rules[Domain rules: withdrawal, gateway, repeat purchase]
  Browser --> Session[sessionStorage: etiqa-proto-v1]
  Session --> State[Per-customer demo balances and business records]
  Rules --> State
  State --> Audit[Audit, notifications, payouts, transactions]
  State --> Reconcile[Simulated bank records and reconciliation]
  State --> Chart[Chart.js payout totals by status]
  Vitest[Vitest tests] --> Rules
```

The browser runs all application behavior. Vite is the development/build tool running on Node.js; there is no Node.js application server or backend. Data and role checks are illustrative. Session state lasts within the tab and is not a database.
