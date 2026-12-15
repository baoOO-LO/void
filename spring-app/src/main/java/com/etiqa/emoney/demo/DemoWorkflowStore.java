package com.etiqa.emoney.demo;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/** Mutable in-memory state for the classroom workflow demonstration only. */
@Component
public class DemoWorkflowStore {
    private static final List<String> ROLES = List.of(
            "CUSTOMER", "FINANCE_OFFICER", "COMPLIANCE_OFFICER", "SYSTEM_ADMIN");
    private final List<Map<String, Object>> users = new ArrayList<>();
    private final List<Map<String, Object>> orders = new ArrayList<>();
    private final List<Map<String, Object>> auditLogs = new ArrayList<>();
    private final List<Map<String, Object>> notifications = new ArrayList<>();
    private final AtomicLong nextOrderId = new AtomicLong(702);

    public DemoWorkflowStore(DemoViewData fixtures) {
        fixtures.users().forEach(row -> users.add(new LinkedHashMap<>(row)));
        fixtures.auditLogs().forEach(row -> auditLogs.add(new LinkedHashMap<>(row)));
        fixtures.notifications().forEach(row -> notifications.add(new LinkedHashMap<>(row)));
        orders.add(order(701L, "Aisyah Ali", "Product C (placeholder)", "RM 45.00",
                "PENDING_REVIEW", "", "2026-12-15 09:00"));
    }

    public synchronized List<Map<String, Object>> users() { return copies(users); }
    public synchronized List<Map<String, Object>> orders() { return copies(orders); }
    public synchronized List<Map<String, Object>> auditLogs() { return copies(auditLogs); }
    public synchronized List<Map<String, Object>> notifications() { return copies(notifications); }

    public synchronized Map<String, Object> userForRole(String role) {
        return users.stream().filter(user -> role.equals(user.get("role")))
                .findFirst().map(LinkedHashMap::new).orElse(null);
    }

    public synchronized boolean updateRole(long userId, String role) {
        if (!ROLES.contains(role)) return false;
        for (Map<String, Object> user : users) {
            if (Long.valueOf(userId).equals(user.get("id"))) {
                user.put("role", role);
                return true;
            }
        }
        return false;
    }

    public synchronized long submitOrder(String customer, long productId, List<Map<String, Object>> products) {
        Map<String, Object> product = products.stream()
                .filter(row -> Long.valueOf(productId).equals(((Number) row.get("id")).longValue()))
                .findFirst().orElse(products.get(0));
        long id = nextOrderId.getAndIncrement();
        orders.add(0, order(id, customer, String.valueOf(product.get("name")),
                String.valueOf(product.get("premium")), "PENDING_REVIEW", "", now()));
        recordAudit(customer, "REINVESTMENT_SUBMITTED", "Order " + id, "PENDING_REVIEW");
        return id;
    }

    public synchronized Map<String, Object> order(long id) {
        return orders.stream().filter(row -> Long.valueOf(id).equals(row.get("id")))
                .findFirst().map(LinkedHashMap::new).orElse(null);
    }

    public synchronized boolean review(long orderId, String decision, String reason, String reviewer) {
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) return false;
        if ("REJECTED".equals(decision) && (reason == null || reason.isBlank())) return false;
        for (Map<String, Object> order : orders) {
            if (Long.valueOf(orderId).equals(order.get("id"))
                    && "PENDING_REVIEW".equals(order.get("status"))) {
                order.put("status", decision);
                order.put("reason", "REJECTED".equals(decision) ? reason.trim() : "");
                order.put("reviewer", reviewer);
                order.put("reviewedAt", now());
                String message = "REJECTED".equals(decision)
                        ? "Order " + orderId + " was rejected: " + reason.trim()
                        : "Order " + orderId + " was approved. Your reinvestment request is complete.";
                notifications.add(0, row("time", now(), "message", message));
                recordAudit(reviewer, "REINVESTMENT_" + decision, "Order " + orderId, decision);
                return true;
            }
        }
        return false;
    }

    public synchronized void recordAudit(String user, String action, String target, String outcome) {
        auditLogs.add(0, row("time", now(), "user", user, "action", action,
                "target", target, "outcome", outcome));
    }

    private static Map<String, Object> order(long id, String customer, String product,
                                              String premium, String status, String reason, String time) {
        return row("id", id, "customer", customer, "product", product, "premium", premium,
                "status", status, "reason", reason, "submittedAt", time,
                "reviewer", "—", "reviewedAt", "—");
    }

    private static List<Map<String, Object>> copies(List<Map<String, Object>> source) {
        return source.stream().map(LinkedHashMap::new).map(row -> (Map<String, Object>) row).toList();
    }

    private static Map<String, Object> row(Object... values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) result.put((String) values[i], values[i + 1]);
        return result;
    }

    private static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
