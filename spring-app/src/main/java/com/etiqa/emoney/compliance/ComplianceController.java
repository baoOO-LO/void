package com.etiqa.emoney.compliance;

import com.etiqa.emoney.demo.DemoWorkflowStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
// M4 classroom review workflow; all state is temporary in-memory demo data.
public class ComplianceController {
    private final DemoWorkflowStore store;

    public ComplianceController(DemoWorkflowStore store) { this.store = store; }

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
            flash.addFlashAttribute("message", "Only Finance Officer or Compliance Officer can review demo orders.");
            return "redirect:/compliance/reports";
        }
        boolean updated = store.review(orderId, decision, reason,
                String.valueOf(session.getAttribute("DEMO_USER_NAME")));
        flash.addFlashAttribute("message", updated
                ? "Order " + orderId + " is now " + decision + ". The audit log and customer notification were updated."
                : "Review was not saved. Rejected orders need a reason, and only pending orders can be reviewed.");
        return "redirect:/compliance/reports";
    }

    @GetMapping("/compliance/audit-logs") public String auditLogs(Model model) {
        model.addAttribute("auditLogs", store.auditLogs());
        return "audit-logs";
    }

    private static boolean reviewer(HttpSession session) {
        Object role = session.getAttribute("DEMO_ROLE");
        return "FINANCE_OFFICER".equals(role) || "COMPLIANCE_OFFICER".equals(role);
    }
}
