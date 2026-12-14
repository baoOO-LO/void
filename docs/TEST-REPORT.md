# Verification report

Verification completed 14 Dec 2026 on Node.js v24.22.3 and pnpm v11.25.0.

## Automated checks

- `pnpm test`: **passed**, 1 test file / 8 tests.
- `pnpm build`: **passed**, Vite produced `dist/index.html`, CSS, and JS bundle.
- `node --check src/main.js`: **passed**.

Coverage includes valid withdrawal; below-minimum and negative withdrawal; insufficient funds; daily limit; unverified bank; gateway success/failure/timeout outcomes; unknown-status resolution; duplicate active purchase; and escalation at the third failure.

## Browser walkthrough

Using one Edge tab and the same `sessionStorage` session:

| Role / step | Observed result |
|---|---|
| Customer: RM 5 withdrawal | Rejected with “Minimum withdrawal is RM 10.00.” |
| Customer: RM 100 withdrawal | Success; wallet fell from RM 1,250 to RM 1,150 and a debit transaction appeared. |
| Finance Officer: P-1001 disbursement | Success; payout status became PAID and a simulated gateway reference was shown. |
| Finance Officer: reconciliation | Run 301 reported 2 matched, 0 unmatched, 1 suspense. P-1001's new reference matched RM 800; the existing unmatched bank record appeared as suspense. |
| Finance dashboard chart | Chart.js canvas was present and rendered from payout totals by status. |
| Compliance Officer | Compliance home and read-only report opened; report showed paid, failed, escalated, withdrawal, and active policy totals. |
| System Administrator | User and role management page opened and displayed all four seeded demo users. |

## Scope and limitations

Browser walkthrough did not exercise every form, every role restriction, gateway timeout reconciliation, or the admin simulator. Automated tests cover the core pure rules but do not replace integration tests. This remains a front-end demo: no real bank transfer, backend authorization, server persistence, or production data protection. Opening balance and sample bank records are explicitly simulated.
