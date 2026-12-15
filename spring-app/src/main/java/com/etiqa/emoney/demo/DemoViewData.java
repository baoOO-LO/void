package com.etiqa.emoney.demo;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
// Demo fixtures only; this is not a DAO and does not read MySQL.
public class DemoViewData {
    public List<Map<String, Object>> products() {
        return List.of(
                Map.of("id", 1, "name", "Product A (placeholder)", "premium", "RM 150.00", "description", "Placeholder cover details"),
                Map.of("id", 2, "name", "Product B (placeholder)", "premium", "RM 300.00", "description", "Placeholder cover details"),
                Map.of("id", 3, "name", "Product C (placeholder)", "premium", "RM 45.00", "description", "Placeholder cover details"));
    }

    public List<Map<String, Object>> payouts() {
        return List.of(
                Map.of("id", 1001, "type", "CLAIM", "beneficiary", "Aisyah Ali", "amount", "RM 800.00", "status", "PENDING"),
                Map.of("id", 1002, "type", "REFUND", "beneficiary", "Aisyah Ali", "amount", "RM 340.50", "status", "FAILED"));
    }

    public List<Map<String, Object>> transactions() {
        return List.of(
                Map.of("time", "2026-12-10 09:12", "type", "CREDIT", "source", "PAYOUT P-1004", "amount", "+ RM 45.00"),
                Map.of("time", "2026-12-08 13:20", "type", "DEBIT", "source", "PURCHASE policy 701", "amount", "- RM 45.00"));
    }

    public List<Map<String, Object>> users() {
        return List.of(
                Map.of("id", 1L, "name", "Aisyah Ali", "username", "aisyah", "role", "CUSTOMER"),
                Map.of("id", 2L, "name", "Nor Hakim", "username", "officer", "role", "FINANCE_OFFICER"),
                Map.of("id", 3L, "name", "Lim Wei Ting", "username", "compliance", "role", "COMPLIANCE_OFFICER"),
                Map.of("id", 4L, "name", "Siti Rahman", "username", "admin", "role", "SYSTEM_ADMIN"));
    }

    public List<Map<String, Object>> notifications() {
        return List.of(
                Map.of("time", "2026-12-10 09:12", "message", "RM 45.00 cashback credited to your eMoney balance."),
                Map.of("time", "2026-12-08 13:20", "message", "You bought Product C (placeholder). RM 45.00 was debited."));
    }

    public List<Map<String, Object>> auditLogs() {
        return List.of(
                Map.of("time", "2026-12-10 09:11", "user", "Nor Hakim", "action", "DISBURSE", "target", "P-1004", "outcome", "SUCCESS"),
                Map.of("time", "2026-12-08 13:20", "user", "Aisyah Ali", "action", "PURCHASE", "target", "Policy 701", "outcome", "SUCCESS"));
    }

    public List<Map<String, Object>> attempts() {
        return List.of(Map.of("number", 1, "result", "FAILED", "reference", "—", "reason", "Demo attempt"));
    }

    public List<Map<String, Object>> reconciliationRows() {
        return List.of(
                Map.of("reference", "MBB-88213", "system", "RM 45.00", "bank", "RM 45.00", "status", "MATCHED", "reason", ""),
                Map.of("reference", "MBB-77001", "system", "—", "bank", "RM 90.00", "status", "SUSPENSE", "reason", "No matching internal payout"));
    }
}
