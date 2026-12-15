package com.etiqa.emoney.demo;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Locale;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Mutable in-memory state for the classroom workflow demonstration only. */
@Component
public class DemoWorkflowStore {
    private static final List<String> ROLES = List.of(
            "CUSTOMER", "FINANCE_OFFICER", "COMPLIANCE_OFFICER", "SYSTEM_ADMIN");
    private final List<Map<String, Object>> users = new ArrayList<>();
    private final List<Map<String, Object>> orders = new ArrayList<>();
    private final List<Map<String, Object>> auditLogs = new ArrayList<>();
    private final List<Map<String, Object>> notifications = new ArrayList<>();
    private final List<String> transactionPopups = new ArrayList<>();
    private final List<Map<String, Object>> payouts = new ArrayList<>();
    private final List<Map<String, Object>> transactions = new ArrayList<>();
    private final List<Map<String, Object>> withdrawals = new ArrayList<>();
    private final List<Map<String, Object>> reconciliation = new ArrayList<>();
    private double balance = 1250.00;
    private String gatewayScenario = "SUCCESS";
    private boolean notificationsEnabled = true;
    private String termsVersion = "1.0";
    private String lastSync = "Not synced yet";
    private final Map<Long,String> emails = new LinkedHashMap<>();
    private final Map<Long,String> passwordHashes = new LinkedHashMap<>();
    private final Map<Long,Integer> loginFailures = new LinkedHashMap<>();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final Map<Long,String> accountStatuses = new LinkedHashMap<>();
    private final AtomicLong nextUserId = new AtomicLong(5);
    private final AtomicLong nextOrderId = new AtomicLong(702);
    private final AtomicLong nextWithdrawalId = new AtomicLong(5001);

    public DemoWorkflowStore(DemoViewData fixtures) {
        fixtures.users().forEach(row -> users.add(new LinkedHashMap<>(row)));
        emails.put(1L,"aisyah@example.com"); emails.put(2L,"officer@example.com"); emails.put(3L,"compliance@example.com"); emails.put(4L,"admin@example.com");
        for(long id=1;id<=4;id++) { accountStatuses.put(id,"ACTIVE"); passwordHashes.put(id,passwordEncoder.encode("Password1")); loginFailures.put(id,0); }
        fixtures.auditLogs().forEach(row -> auditLogs.add(new LinkedHashMap<>(row)));
        fixtures.notifications().forEach(row -> notifications.add(new LinkedHashMap<>(row)));
        Map<String,Object> seededOrder=order(701L, "Aisyah Ali", "Product C (placeholder)", "RM 45.00", "PENDING_REVIEW", "", "2026-12-15 09:00");
        seededOrder.put("amountValue",45.00); seededOrder.put("productId",3L); orders.add(seededOrder);
        payouts.add(row("id", 1001L, "type", "CLAIM", "beneficiary", "Aisyah Ali", "amount", 800.00, "status", "PENDING", "attempts", 0,"date",now().substring(0,10)));
        payouts.add(row("id", 1002L, "type", "REFUND", "beneficiary", "Aisyah Ali", "amount", 340.50, "status", "FAILED", "attempts", 1,"date",now().substring(0,10)));
        transactions.add(row("time", now(), "type", "CREDIT", "source", "Opening balance", "amount", 1250.00, "status", "SUCCESS"));
        reconciliation.add(row("reference", "MBB-88213", "system", 45.00, "bank", 45.00, "status", "UNMATCHED", "reason", ""));
        reconciliation.add(row("reference", "MBB-77001", "system", null, "bank", 90.00, "status", "SUSPENSE", "reason", "No matching internal transaction"));
    }

    public synchronized List<Map<String, Object>> users() { return users.stream().map(u->{Map<String,Object> x=new LinkedHashMap<>(u);x.put("status",accountStatuses.get(u.get("id")));x.put("email",emails.get(u.get("id")));return x;}).toList(); }
    public List<Map<String,Object>> demoCredentials() { return List.of(
            row("email","aisyah@example.com","role","Customer","password","Password1"),
            row("email","officer@example.com","role","Finance Officer","password","Password1"),
            row("email","compliance@example.com","role","Compliance Officer","password","Password1"),
            row("email","admin@example.com","role","System Admin","password","Password1")); }
    public synchronized List<Map<String, Object>> orders() { return copies(orders); }
    public synchronized List<Map<String, Object>> auditLogs() { return copies(auditLogs); }
    public synchronized List<Map<String, Object>> notifications() { return copies(notifications); }
    public synchronized List<Map<String, Object>> payouts() { return copies(payouts); }
    public synchronized List<Map<String, Object>> transactions() { return copies(transactions); }
    public synchronized List<Map<String, Object>> reconciliationRows() { return copies(reconciliation); }
    public synchronized List<Map<String,Object>> withdrawals() { return copies(withdrawals); }
    public synchronized double balance() { return balance - withdrawals.stream().filter(w -> "PENDING".equals(w.get("status"))).mapToDouble(w -> ((Number)w.get("amount")).doubleValue()).sum(); }
    public synchronized Map<String, Object> withdrawal(long id) { return withdrawals.stream().filter(x -> Long.valueOf(id).equals(x.get("id"))).findFirst().map(LinkedHashMap::new).orElse(null); }
    public synchronized String gatewayScenario() { return gatewayScenario; }
    public synchronized boolean notificationsEnabled() { return notificationsEnabled; }
    public synchronized void notificationsEnabled(boolean enabled) { notificationsEnabled=enabled; }
    public synchronized String consumeTransactionPopup() { return transactionPopups.isEmpty()?null:transactionPopups.remove(0); }
    private void customerNotice(String message, boolean transactionSucceeded) {
        notifications.add(0,row("time",now(),"message",message));
        if(transactionSucceeded && notificationsEnabled) transactionPopups.add(message);
    }
    public synchronized String termsVersion() { return termsVersion; }
    public synchronized List<Map<String,Object>> customerOrders(String customer) { return orders.stream().filter(o -> customer.equals(o.get("customer"))).<Map<String,Object>>map(o -> new LinkedHashMap<>(o)).toList(); }
    public synchronized void newProductAlert(String product) { customerNotice("New insurance product available: "+product,false); }
    public synchronized String sync(String actor) { lastSync=now(); recordAudit(actor,"PAYMENT_POLICY_SYNC","demo records","SUCCESS"); return lastSync; }
    public synchronized String lastSync() { return lastSync; }
    public synchronized boolean setGatewayScenario(String scenario) {
        if (!List.of("SUCCESS", "FAILED", "TIMEOUT").contains(scenario)) return false;
        gatewayScenario = scenario; return true;
    }
    public synchronized boolean payout(long id, boolean retry, String actor) {
        for (Map<String,Object> p : payouts) if (Long.valueOf(id).equals(p.get("id"))) {
            String status = String.valueOf(p.get("status"));
            if ((!retry && !"PENDING".equals(status)) || (retry && !List.of("FAILED","TIMED_OUT").contains(status))) return false;
            int attempts = ((Number)p.get("attempts")).intValue();
            if (attempts >= 3) return false;
            attempts++; p.put("attempts", attempts);
            String result = "SUCCESS".equals(gatewayScenario) ? "PAID" : "TIMEOUT".equals(gatewayScenario) ? "TIMED_OUT" : "FAILED";
            p.put("status", result);
            if ("PAID".equals(result)) {
                balance += ((Number)p.get("amount")).doubleValue();
                transactions.add(0, row("time", now(), "type", "CREDIT", "source", "PAYOUT P-"+id, "amount", ((Number)p.get("amount")).doubleValue(), "status", "SUCCESS"));
                customerNotice("A payout was credited to your eMoney wallet.",true);
            }
            recordAudit(actor, retry ? "PAYOUT_RETRY" : "PAYOUT_SEND", "Payout " + id, result); return true;
        } return false;
    }
    public synchronized Long withdraw(double amount, String bankAccount, String actor) {
        double reserved = withdrawals.stream().filter(w -> List.of("PENDING", "SUCCESS").contains(w.get("status"))).mapToDouble(w -> ((Number)w.get("amount")).doubleValue()).sum();
        double daily = withdrawals.stream().filter(w -> now().substring(0,10).equals(w.get("day")) && List.of("PENDING", "SUCCESS").contains(w.get("status"))).mapToDouble(w -> ((Number)w.get("amount")).doubleValue()).sum();
        if (amount < 10 || amount > balance-reserved || daily+amount > 5000) return null;
        long id=nextWithdrawalId.getAndIncrement();
        String status="SUCCESS".equals(gatewayScenario)?"SUCCESS":"TIMEOUT".equals(gatewayScenario)?"PENDING":"FAILED";
        Map<String,Object> w=row("id",id,"amount",amount,"bankAccount",bankAccount,"status",status,"day",now().substring(0,10),"date",now().substring(0,10)); withdrawals.add(0,w);
        if ("SUCCESS".equals(status)) { balance-=amount; transactions.add(0,row("time",now(),"type","DEBIT","source","WITHDRAWAL W-"+id,"amount",-amount,"status",status)); customerNotice("Your withdrawal of RM "+String.format(java.util.Locale.ROOT,"%.2f",amount)+" was completed.",true); }
        recordAudit(actor,"WITHDRAWAL", "Withdrawal " + id,status); return id;
    }
    public synchronized void reconcile() {
        for (Map<String,Object> r: reconciliation) if ("UNMATCHED".equals(r.get("status"))) {
            if (r.get("system") == null) { r.put("status","SUSPENSE"); r.put("reason","No matching internal transaction"); }
            else if (Double.compare(((Number)r.get("system")).doubleValue(),((Number)r.get("bank")).doubleValue())==0) { r.put("status","MATCHED"); }
            else { r.put("status","UNMATCHED"); r.put("reason","Amount mismatch"); }
        }
        recordAudit("Finance Officer","RECONCILE","latest run","SUCCESS");
    }

    public synchronized Map<String, Object> userForRole(String role) {
        return users.stream().filter(user -> role.equals(user.get("role")) && "ACTIVE".equals(accountStatuses.get(user.get("id"))))
                .findFirst().map(LinkedHashMap::new).orElse(null);
    }
    public synchronized Map<String,Object> authenticate(String email,String password) {
        Long id=emails.entrySet().stream().filter(e->e.getValue().equalsIgnoreCase(email==null?"":email.trim())).map(Map.Entry::getKey).findFirst().orElse(null);
        if(id==null || !"ACTIVE".equals(accountStatuses.get(id)) || !passwordEncoder.matches(password==null?"":password,passwordHashes.get(id))) {
            if(id!=null && "ACTIVE".equals(accountStatuses.get(id))) { int failures=loginFailures.merge(id,1,Integer::sum); if(failures>=3) accountStatuses.put(id,"LOCKED"); }
            return null;
        }
        loginFailures.put(id,0);
        return users.stream().filter(u->Long.valueOf(id).equals(u.get("id"))).findFirst().map(LinkedHashMap::new).orElse(null);
    }

    public synchronized boolean updateRole(long userId, String role) {
        if (!ROLES.contains(role)) return false;
        if ("SYSTEM_ADMIN".equals(role) && accountStatuses.values().stream().filter("ACTIVE"::equals).count()==0) return false;
        if (users.stream().filter(u -> "SYSTEM_ADMIN".equals(u.get("role")) && "ACTIVE".equals(accountStatuses.get(u.get("id")))).count()==1) {
            for(Map<String,Object> u:users) if(Long.valueOf(userId).equals(u.get("id")) && "SYSTEM_ADMIN".equals(u.get("role")) && !"SYSTEM_ADMIN".equals(role)) return false;
        }
        for (Map<String, Object> user : users) {
            if (Long.valueOf(userId).equals(user.get("id"))) {
                user.put("role", role);
                return true;
            }
        }
        return false;
    }
    public synchronized boolean registerUser(String name,String email,String mobile,String password) {
        if(name==null||name.isBlank()||email==null||!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")||mobile==null||mobile.isBlank()||password==null||!password.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$")||emails.containsValue(email.trim().toLowerCase(Locale.ROOT))) return false;
        long id=nextUserId.getAndIncrement(); users.add(row("id",id,"name",name.trim(),"username",email.trim(),"role","CUSTOMER")); emails.put(id,email.trim().toLowerCase(Locale.ROOT)); passwordHashes.put(id,passwordEncoder.encode(password)); loginFailures.put(id,0); accountStatuses.put(id,"ACTIVE"); return true;
    }
    public synchronized Map<String,Object> findUser(String query) {
        return users.stream().filter(u -> String.valueOf(u.get("id")).equals(query) || String.valueOf(u.get("username")).equalsIgnoreCase(query) || String.valueOf(emails.get(u.get("id"))).equalsIgnoreCase(query)).findFirst().map(u->{Map<String,Object> copy=new LinkedHashMap<>(u);copy.put("status",accountStatuses.get(u.get("id")));return copy;}).orElse(null);
    }
    public synchronized boolean unlockUser(long id) { if(!"LOCKED".equals(accountStatuses.get(id))) return false; accountStatuses.put(id,"ACTIVE"); return true; }
    public synchronized boolean lockUser(long id) { if(!accountStatuses.containsKey(id)||"SYSTEM_ADMIN".equals(users.stream().filter(u->Long.valueOf(id).equals(u.get("id"))).map(u->u.get("role")).findFirst().orElse(""))) return false; accountStatuses.put(id,"LOCKED"); return true; }

    public synchronized long submitOrder(String customer, long productId, List<Map<String, Object>> products) {
        Map<String, Object> product = products.stream()
                .filter(row -> Long.valueOf(productId).equals(((Number) row.get("id")).longValue()))
                .findFirst().orElse(products.get(0));
        double amount=Double.parseDouble(String.valueOf(product.get("premium")).replaceAll("[^0-9.]", ""));
        if(amount>balance()) return -1;
        boolean already=orders.stream().anyMatch(o -> customer.equals(o.get("customer")) && product.get("name").equals(o.get("product")) && "APPROVED".equals(o.get("status")));
        if(already) return -2;
        long id = nextOrderId.getAndIncrement();
        Map<String,Object> saved=order(id, customer, String.valueOf(product.get("name")), String.valueOf(product.get("premium")), "PENDING_REVIEW", "", now());
        saved.put("amountValue",amount); saved.put("productId",productId); orders.add(0,saved);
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
                if ("APPROVED".equals(decision) && ((Number)order.get("amountValue")).doubleValue() > balance()) return false;
                order.put("status", decision);
                order.put("reason", "REJECTED".equals(decision) ? reason.trim() : "");
                order.put("reviewer", reviewer);
                order.put("reviewedAt", now());
                if ("APPROVED".equals(decision)) {
                    double amount=((Number)order.get("amountValue")).doubleValue(); balance-=amount;
                    transactions.add(0,row("time",now(),"type","DEBIT","source","PURCHASE policy "+orderId,"amount",-amount,"status","SUCCESS"));
                }
                String message = "REJECTED".equals(decision)
                        ? "Order " + orderId + " was rejected: " + reason.trim()
                        : "Order " + orderId + " was approved. Your reinvestment request is complete.";
                customerNotice(message,"APPROVED".equals(decision));
                recordAudit(reviewer, "REINVESTMENT_" + decision, "Order " + orderId, decision);
                return true;
            }
        }
        return false;
    }

    public synchronized void recordAudit(String user, String action, String target, String outcome) {
        String module=action.startsWith("PAYOUT")?"M1":action.startsWith("WITHDRAWAL")?"M2":action.startsWith("REINVESTMENT")?"M3":action.startsWith("VIEW_COMPLIANCE")||action.startsWith("VIEW_AUDIT")||action.startsWith("AUDIT")?"M4":action.contains("ROLE")||action.contains("ACCOUNT")||action.contains("DEMO_ROLE")?"M5":action.startsWith("GATEWAY")||action.startsWith("PAYMENT_POLICY")?"M6":action.startsWith("NOTIFICATION")?"M7":action.startsWith("RECONCILE")?"M8":"SYSTEM";
        auditLogs.add(0, row("time", now(), "user", user, "action", action, "module",module,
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
