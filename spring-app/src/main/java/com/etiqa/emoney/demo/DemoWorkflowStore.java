package com.etiqa.emoney.demo;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Temporary data for the Phase 1 MVC demonstration. */
@Component
public class DemoWorkflowStore {
    private static final List<String> ROLES = List.of(
            "CUSTOMER", "FINANCE_OFFICER", "COMPLIANCE_OFFICER", "SYSTEM_ADMIN");
    private final List<Map<String, Object>> users = new ArrayList<>();
    private final List<Map<String, Object>> orders = new ArrayList<>();
    private final List<Map<String, Object>> payouts = new ArrayList<>();
    private final List<Map<String, Object>> claims = new ArrayList<>();
    private final List<Map<String, Object>> withdrawals = new ArrayList<>();
    private final List<Map<String, Object>> transactions = new ArrayList<>();
    private final List<Map<String, Object>> notifications = new ArrayList<>();
    private final List<Map<String, Object>> auditLogs = new ArrayList<>();
    private final List<Map<String, Object>> reconciliation = new ArrayList<>();
    private final Map<Long, String> passwordHashes = new LinkedHashMap<>();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private long nextUserId = 5;
    private long nextOrderId = 702;
    private long nextWithdrawalId = 5001;
    private long nextClaimId = 8001;
    private long nextPayoutId = 1003;
    private double balance = 1250;
    private String gatewayScenario = "SUCCESS";
    private boolean notificationsEnabled = true;
    private String transactionPopup;
    private String lastSync = "Not synced yet";

    public DemoWorkflowStore(DemoViewData fixtures) {
        fixtures.users().forEach(user -> users.add(new LinkedHashMap<>(user)));
        String hash = passwordEncoder.encode("Password1");
        String[] emails = {"aisyah@example.com", "officer@example.com", "compliance@example.com", "admin@example.com"};
        for (int i = 0; i < emails.length; i++) {
            Map<String, Object> user = users.get(i);
            user.put("email", emails[i]);
            passwordHashes.put((Long) user.get("id"), hash);
        }
        fixtures.auditLogs().forEach(row -> auditLogs.add(new LinkedHashMap<>(row)));
        fixtures.notifications().forEach(row -> notifications.add(new LinkedHashMap<>(row)));
        Map<String, Object> order = row("id", 701L, "customer", "Aisyah Ali", "product",
                "Product C (placeholder)", "premium", "RM 45.00", "amountValue", 45.0,
                "productId", 3L, "status", "PENDING_REVIEW", "reason", "",
                "submittedAt", "2026-12-15 09:00", "reviewer", "—", "reviewedAt", "—");
        orders.add(order);
        Map<String, Object> existingPolicy = new LinkedHashMap<>(order);
        existingPolicy.put("id", 700L);
        existingPolicy.put("status", "APPROVED");
        existingPolicy.put("reviewer", "Finance Officer");
        existingPolicy.put("reviewedAt", "2026-12-14 09:00");
        orders.add(existingPolicy);
        payouts.add(row("id", 1001L, "type", "CLAIM", "beneficiary", "Aisyah Ali",
                "amount", 800.0, "status", "PENDING", "attempts", 0, "date", today()));
        payouts.add(row("id", 1002L, "type", "REFUND", "beneficiary", "Aisyah Ali",
                "amount", 340.50, "status", "FAILED", "attempts", 1, "date", today()));
        transactions.add(row("time", now(), "type", "CREDIT", "source", "Opening balance",
                "amount", 1250.0, "status", "SUCCESS"));
        reconciliation.add(row("reference", "MBB-88213", "system", 45.0, "bank", 45.0,
                "status", "UNMATCHED", "reason", ""));
        reconciliation.add(row("reference", "MBB-77001", "system", null, "bank", 90.0,
                "status", "SUSPENSE", "reason", "No matching internal transaction"));
    }

    public synchronized List<Map<String, Object>> users() { return copies(users); }
    public synchronized List<Map<String, Object>> orders() { return copies(orders); }
    public synchronized List<Map<String, Object>> payouts() { return copies(payouts); }
    public synchronized List<Map<String, Object>> withdrawals() { return copies(withdrawals); }
    public synchronized List<Map<String, Object>> transactions() { return copies(transactions); }
    public synchronized List<Map<String, Object>> notifications() { return copies(notifications); }
    public synchronized List<Map<String, Object>> auditLogs() { return copies(auditLogs); }
    public synchronized List<Map<String, Object>> reconciliationRows() { return copies(reconciliation); }

    public synchronized Map<String, Object> authenticate(String email, String password) {
        if (email == null || password == null) return null;
        for (Map<String, Object> user : users) {
            if (email.trim().equalsIgnoreCase(String.valueOf(user.get("email")))
                    && passwordEncoder.matches(password, passwordHashes.get((Long) user.get("id")))) {
                return new LinkedHashMap<>(user);
            }
        }
        return null;
    }

    public synchronized boolean registerUser(String name, String email, String mobile, String password) {
        if (name == null || name.isBlank() || email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
                || mobile == null || mobile.isBlank() || password == null
                || !password.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$") || findUser(email.trim()) != null) return false;
        long id = nextUserId++;
        users.add(row("id", id, "name", name.trim(), "username", email.trim(),
                "email", email.trim(), "role", "CUSTOMER"));
        passwordHashes.put(id, passwordEncoder.encode(password));
        return true;
    }

    public synchronized Map<String, Object> findUser(String query) {
        for (Map<String, Object> user : users) {
            if (String.valueOf(user.get("id")).equals(query)
                    || String.valueOf(user.get("email")).equalsIgnoreCase(query)
                    || String.valueOf(user.get("username")).equalsIgnoreCase(query)) return new LinkedHashMap<>(user);
        }
        return null;
    }

    public synchronized boolean updateRole(long id, String role) {
        if (!ROLES.contains(role)) return false;
        for (Map<String, Object> user : users) {
            if (Long.valueOf(id).equals(user.get("id"))) {
                user.put("role", role);
                return true;
            }
        }
        return false;
    }

    public synchronized double balance() {
        return balance - withdrawals.stream().filter(w -> "PENDING".equals(w.get("status")))
                .mapToDouble(w -> ((Number) w.get("amount")).doubleValue()).sum();
    }

    public synchronized Map<String, Object> withdrawal(long id) { return find(withdrawals, id); }
    public synchronized Map<String, Object> order(long id) { return find(orders, id); }
    public synchronized List<Map<String, Object>> customerOrders(String customer) {
        return copies(orders.stream().filter(o -> customer.equals(o.get("customer"))).toList());
    }

    public synchronized long submitOrder(String customer, long productId, List<Map<String, Object>> products) {
        Map<String, Object> product = products.stream()
                .filter(p -> ((Number) p.get("id")).longValue() == productId).findFirst().orElse(null);
        if (product == null) return -2;
        double amount = Double.parseDouble(String.valueOf(product.get("premium")).replaceAll("[^0-9.]", ""));
        if (amount > balance()) return -1;
        long id = nextOrderId++;
        orders.add(0, row("id", id, "customer", customer, "product", product.get("name"),
                "premium", product.get("premium"), "amountValue", amount, "productId", productId,
                "status", "PENDING_REVIEW", "reason", "", "submittedAt", now(),
                "reviewer", "—", "reviewedAt", "—"));
        recordAudit(customer, "REINVESTMENT_SUBMITTED", "Order " + id, "PENDING_REVIEW");
        return id;
    }

    public synchronized boolean review(long id, String decision, String reason, String reviewer) {
        Map<String, Object> order = lookup(orders, id);
        if (order == null || !"PENDING_REVIEW".equals(order.get("status"))
                || !List.of("APPROVED", "REJECTED").contains(decision)) return false;
        if ("REJECTED".equals(decision) && (reason == null || reason.isBlank())) return false;
        double amount = ((Number) order.get("amountValue")).doubleValue();
        if ("APPROVED".equals(decision) && amount > balance()) return false;
        order.put("status", decision);
        order.put("reason", "REJECTED".equals(decision) ? reason.trim() : "");
        order.put("reviewer", reviewer);
        order.put("reviewedAt", now());
        if ("APPROVED".equals(decision)) creditOrDebit(-amount, "PURCHASE policy " + id);
        notice("Order " + id + " was " + decision.toLowerCase(java.util.Locale.ROOT)
                + ("REJECTED".equals(decision) ? ": " + reason.trim() : ""), "APPROVED".equals(decision));
        recordAudit(reviewer, "REINVESTMENT_" + decision, "Order " + id, decision);
        return true;
    }

    public synchronized boolean payout(long id, boolean retry, String actor) {
        Map<String, Object> payout = lookup(payouts, id);
        if (payout == null) return false;
        String status = String.valueOf(payout.get("status"));
        if (retry ? !List.of("FAILED", "TIMED_OUT").contains(status) : !"PENDING".equals(status)) return false;
        payout.put("attempts", ((Number) payout.get("attempts")).intValue() + 1);
        String result = switch (gatewayScenario) {
            case "SUCCESS" -> "PAID";
            case "TIMEOUT" -> "TIMED_OUT";
            default -> "FAILED";
        };
        payout.put("status", result);
        if ("PAID".equals(result)) {
            creditOrDebit(((Number) payout.get("amount")).doubleValue(), "PAYOUT P-" + id);
            notice("A payout was credited to your eMoney wallet.", true);
        }
        recordAudit(actor, retry ? "PAYOUT_RETRY" : "PAYOUT_SEND", "Payout " + id, result);
        return true;
    }

    public synchronized Long withdraw(double amount, String bankAccount, String actor) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > balance()
                || bankAccount == null || bankAccount.isBlank()) return null;
        long id = nextWithdrawalId++;
        String status = switch (gatewayScenario) {
            case "SUCCESS" -> "SUCCESS";
            case "TIMEOUT" -> "PENDING";
            default -> "FAILED";
        };
        withdrawals.add(0, row("id", id, "amount", amount, "bankAccount", bankAccount,
                "status", status, "date", today()));
        if ("SUCCESS".equals(status)) {
            creditOrDebit(-amount, "WITHDRAWAL W-" + id);
            notice("Your withdrawal of RM " + String.format(java.util.Locale.ROOT, "%.2f", amount) + " was completed.", true);
        }
        recordAudit(actor, "WITHDRAWAL", "Withdrawal " + id, status);
        return id;
    }

    public synchronized List<Map<String, Object>> approvedPolicies(String customer) {
        return copies(orders.stream().filter(o -> customer.equals(o.get("customer"))
                && "APPROVED".equals(o.get("status"))).toList());
    }

    public synchronized List<Map<String, Object>> claimRequests(String customer) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> claim : claims) {
            if (customer != null && !customer.equals(claim.get("customer"))) continue;
            Map<String, Object> copy = new LinkedHashMap<>(claim);
            Object payoutId = claim.get("payoutId");
            Map<String, Object> payout = payoutId == null ? null : lookup(payouts, ((Number) payoutId).longValue());
            copy.put("payoutStatus", payout == null ? "—" : payout.get("status"));
            rows.add(copy);
        }
        return rows;
    }

    public synchronized boolean submitClaim(String customer, long policyId, String incidentDate,
                                            String reason, double amount) {
        Map<String, Object> policy = lookup(orders, policyId);
        if (policy == null || !customer.equals(policy.get("customer"))
                || !"APPROVED".equals(policy.get("status")) || reason == null || reason.isBlank()
                || !Double.isFinite(amount) || amount <= 0) return false;
        long id = nextClaimId++;
        claims.add(0, row("id", id, "policyId", policyId, "product", policy.get("product"),
                "customer", customer, "incidentDate", incidentDate, "reason", reason.trim(),
                "amount", amount, "status", "PENDING_REVIEW", "payoutId", null));
        recordAudit(customer, "CLAIM_SUBMITTED", "Claim " + id, "PENDING_REVIEW");
        return true;
    }

    public synchronized boolean reviewClaim(long id, String decision, String reason, String reviewer) {
        Map<String, Object> claim = lookup(claims, id);
        if (claim == null || !"PENDING_REVIEW".equals(claim.get("status"))
                || !("APPROVED".equals(decision) || "REJECTED".equals(decision))) return false;
        if ("REJECTED".equals(decision) && (reason == null || reason.isBlank())) return false;
        claim.put("status", decision);
        claim.put("reviewReason", "REJECTED".equals(decision) ? reason.trim() : "");
        if ("APPROVED".equals(decision)) {
            long payoutId = nextPayoutId++;
            payouts.add(0, row("id", payoutId, "type", "CLAIM", "beneficiary", claim.get("customer"),
                    "amount", claim.get("amount"), "status", "PENDING", "attempts", 0, "date", today()));
            claim.put("payoutId", payoutId);
        }
        notice("Claim " + id + " was " + decision.toLowerCase(java.util.Locale.ROOT) + ".", false);
        recordAudit(reviewer, "CLAIM_" + decision, "Claim " + id, decision);
        return true;
    }

    public synchronized void reconcile() {
        for (Map<String, Object> row : reconciliation) {
            if (row.get("system") == null) {
                row.put("status", "SUSPENSE");
                row.put("reason", "No matching internal transaction");
            } else if (Double.compare(((Number) row.get("system")).doubleValue(),
                    ((Number) row.get("bank")).doubleValue()) == 0) {
                row.put("status", "MATCHED");
                row.put("reason", "");
            } else {
                row.put("status", "UNMATCHED");
                row.put("reason", "Amount mismatch");
            }
        }
        recordAudit("Finance Officer", "RECONCILE", "latest run", "SUCCESS");
    }

    public synchronized String gatewayScenario() { return gatewayScenario; }
    public synchronized boolean setGatewayScenario(String scenario) {
        if (!List.of("SUCCESS", "FAILED", "TIMEOUT").contains(scenario)) return false;
        gatewayScenario = scenario;
        return true;
    }
    public synchronized String sync(String actor) {
        lastSync = now();
        recordAudit(actor, "PAYMENT_POLICY_SYNC", "demo records", "SUCCESS");
        return lastSync;
    }
    public synchronized String lastSync() { return lastSync; }
    public synchronized String termsVersion() { return "1.0"; }
    public synchronized boolean notificationsEnabled() { return notificationsEnabled; }
    public synchronized void notificationsEnabled(boolean enabled) { notificationsEnabled = enabled; }
    public synchronized String consumeTransactionPopup() {
        String message = transactionPopup;
        transactionPopup = null;
        return message;
    }

    public synchronized void recordAudit(String user, String action, String target, String outcome) {
        String module = (action.startsWith("PAYOUT") || action.startsWith("CLAIM")) ? "M1" : action.startsWith("WITHDRAWAL") ? "M2"
                : action.startsWith("REINVESTMENT") ? "M3" : action.startsWith("VIEW_") ? "M4"
                : action.contains("ROLE") || action.startsWith("LOGIN") || action.equals("REGISTER") ? "M5"
                : action.startsWith("GATEWAY") || action.startsWith("PAYMENT_POLICY") ? "M6"
                : action.startsWith("RECONCILE") ? "M8" : "SYSTEM";
        auditLogs.add(0, row("time", now(), "user", user, "action", action,
                "module", module, "target", target, "outcome", outcome));
    }

    private void creditOrDebit(double amount, String source) {
        balance += amount;
        transactions.add(0, row("time", now(), "type", amount >= 0 ? "CREDIT" : "DEBIT",
                "source", source, "amount", amount, "status", "SUCCESS"));
    }
    private void notice(String message, boolean popup) {
        notifications.add(0, row("time", now(), "message", message));
        if (popup && notificationsEnabled) transactionPopup = message;
    }
    private static Map<String, Object> lookup(List<Map<String, Object>> rows, long id) {
        return rows.stream().filter(row -> Long.valueOf(id).equals(row.get("id"))).findFirst().orElse(null);
    }
    private static Map<String, Object> find(List<Map<String, Object>> rows, long id) {
        Map<String, Object> row = lookup(rows, id);
        return row == null ? null : new LinkedHashMap<>(row);
    }
    private static List<Map<String, Object>> copies(List<Map<String, Object>> rows) {
        return rows.stream().map(row -> (Map<String, Object>) new LinkedHashMap<>(row)).toList();
    }
    private static Map<String, Object> row(Object... values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) result.put((String) values[i], values[i + 1]);
        return result;
    }
    private static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    private static String today() { return now().substring(0, 10); }
}
