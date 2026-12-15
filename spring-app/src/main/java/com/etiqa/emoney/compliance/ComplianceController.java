package com.etiqa.emoney.compliance;

import com.etiqa.emoney.demo.DemoWorkflowStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
// M4 classroom review workflow; all state is temporary in-memory demo data.
public class ComplianceController {
    private final DemoWorkflowStore store;

    public ComplianceController(DemoWorkflowStore store) { this.store = store; }

    @GetMapping("/regulatory-reports") public String regulatoryReport(
            @RequestParam(required=false) String startDate, @RequestParam(required=false) String endDate,
            HttpSession session, Model model) {
        if(!"COMPLIANCE_OFFICER".equals(session.getAttribute("DEMO_ROLE"))) { store.recordAudit(String.valueOf(session.getAttribute("DEMO_USER_NAME")),"VIEW_COMPLIANCE_REPORT","date range","DENIED"); return "access-denied"; }
        model.addAttribute("startDate",startDate); model.addAttribute("endDate",endDate);
        List<Map<String,Object>> rows=new ArrayList<>();
        boolean valid=startDate!=null && endDate!=null && !startDate.isBlank() && !endDate.isBlank();
        if(valid) try { valid=!LocalDate.parse(endDate).isBefore(LocalDate.parse(startDate)); } catch(Exception e) { valid=false; }
        model.addAttribute("validRange",valid);
        if(valid) {
            store.payouts().stream().filter(p -> List.of("FAILED","TIMED_OUT").contains(p.get("status")) && String.valueOf(p.get("date")).compareTo(startDate)>=0 && String.valueOf(p.get("date")).compareTo(endDate)<=0).forEach(p->rows.add(Map.of("category","Payout","reference","P-"+p.get("id"),"amount",p.get("amount"),"status",p.get("status"),"exception","Payout requires follow-up")));
            store.withdrawals().stream().filter(w -> "FAILED".equals(w.get("status")) && String.valueOf(w.get("date")).compareTo(startDate)>=0 && String.valueOf(w.get("date")).compareTo(endDate)<=0).forEach(w->rows.add(Map.of("category","Withdrawal","reference","W-"+w.get("id"),"amount",w.get("amount"),"status",w.get("status"),"exception","Withdrawal rejected or failed")));
            store.recordAudit(String.valueOf(session.getAttribute("DEMO_USER_NAME")),"VIEW_COMPLIANCE_REPORT","date range","SUCCESS");
        }
        model.addAttribute("reportRows",rows); return "regulatory-report";
    }

    @GetMapping("/compliance/reports") public String reports(Model model, HttpSession session) {
        model.addAttribute("orders", store.orders());
        model.addAttribute("canReview", reviewer(session));
        model.addAttribute("pendingCount", store.orders().stream().filter(row -> "PENDING_REVIEW".equals(row.get("status"))).count());
        model.addAttribute("approvedCount", store.orders().stream().filter(row -> "APPROVED".equals(row.get("status"))).count());
        model.addAttribute("rejectedCount", store.orders().stream().filter(row -> "REJECTED".equals(row.get("status"))).count());
        return "compliance-reports";
    }

    @PostMapping("/compliance/reports") public String review(
            @RequestParam Long orderId, @RequestParam String decision,
            @RequestParam(required = false) String reason,
            HttpSession session, RedirectAttributes flash) {
        if (!reviewer(session)) {
            flash.addFlashAttribute("message", "Only Finance Officer can review demo orders.");
            return "redirect:/compliance/reports";
        }
        boolean updated = store.review(orderId, decision, reason,
                String.valueOf(session.getAttribute("DEMO_USER_NAME")));
        flash.addFlashAttribute("message", updated
                ? "Order " + orderId + " is now " + decision + ". The audit log and customer notification were updated."
                : "Review was not saved. Rejections need a reason, approvals need sufficient wallet balance, and only pending orders can be reviewed.");
        return "redirect:/compliance/reports";
    }

    @GetMapping("/compliance/audit-logs") public String auditLogs(
            @RequestParam(required=false) String user, @RequestParam(required=false) String action,
            @RequestParam(required=false) String module, HttpSession session, Model model) {
        if(!"COMPLIANCE_OFFICER".equals(session.getAttribute("DEMO_ROLE"))) { store.recordAudit(String.valueOf(session.getAttribute("DEMO_USER_NAME")),"VIEW_AUDIT_LOG","audit log","DENIED"); return "access-denied"; }
        var rows=store.auditLogs().stream()
                .filter(r -> user==null||user.isBlank()||String.valueOf(r.get("user")).toLowerCase().contains(user.toLowerCase()))
                .filter(r -> action==null||action.isBlank()||String.valueOf(r.get("action")).toLowerCase().contains(action.toLowerCase()))
                .filter(r -> module==null||module.isBlank()||String.valueOf(r.get("module")).equalsIgnoreCase(module))
                .toList();
        model.addAttribute("auditLogs", rows); model.addAttribute("filterUser",user); model.addAttribute("filterAction",action); model.addAttribute("filterModule",module);
        return "audit-logs";
    }

    private static boolean reviewer(HttpSession session) {
        Object role = session.getAttribute("DEMO_ROLE");
        return "FINANCE_OFFICER".equals(role);
    }
}
