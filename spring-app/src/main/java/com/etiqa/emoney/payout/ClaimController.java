package com.etiqa.emoney.payout;

import com.etiqa.emoney.demo.DemoWorkflowStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Controller
public class ClaimController {
    private final DemoWorkflowStore store;

    public ClaimController(DemoWorkflowStore store) { this.store = store; }

    @GetMapping("/claims")
    public String claims(HttpSession session, Model model) {
        if (!"CUSTOMER".equals(session.getAttribute("DEMO_ROLE"))) return "redirect:/login";
        String customer = String.valueOf(session.getAttribute("DEMO_USER_NAME"));
        model.addAttribute("claims", store.claimRequests(customer));
        model.addAttribute("payouts", store.payouts().stream()
                .filter(p -> customer.equals(p.get("beneficiary"))).toList());
        return "claim-status";
    }

    @GetMapping("/claims/new")
    public String form(HttpSession session, Model model) {
        if (!"CUSTOMER".equals(session.getAttribute("DEMO_ROLE"))) return "redirect:/login";
        model.addAttribute("policies", store.approvedPolicies(String.valueOf(session.getAttribute("DEMO_USER_NAME"))));
        return "claim-form";
    }

    @PostMapping("/claims")
    public String submit(@RequestParam long policyId, @RequestParam String incidentDate,
                         @RequestParam String reason, @RequestParam double amount,
                         HttpSession session, RedirectAttributes flash) {
        if (!"CUSTOMER".equals(session.getAttribute("DEMO_ROLE"))) return "redirect:/login";
        boolean validDate;
        try { validDate = !LocalDate.parse(incidentDate).isAfter(LocalDate.now()); }
        catch (DateTimeParseException e) { validDate = false; }
        String customer = String.valueOf(session.getAttribute("DEMO_USER_NAME"));
        if (!validDate || !store.submitClaim(customer, policyId, incidentDate, reason, amount)) {
            flash.addFlashAttribute("message", "Select an approved policy and enter a valid date, reason and amount.");
            return "redirect:/claims/new";
        }
        flash.addFlashAttribute("message", "Claim submitted for review.");
        return "redirect:/claims";
    }

    @GetMapping("/claims/review")
    public String reviewPage(HttpSession session, Model model) {
        if (!"FINANCE_OFFICER".equals(session.getAttribute("DEMO_ROLE"))) return "access-denied";
        model.addAttribute("claims", store.claimRequests(null));
        return "claim-review";
    }

    @PostMapping("/claims/{id}/review")
    public String review(@PathVariable long id, @RequestParam String decision,
                         @RequestParam(required = false) String reason, HttpSession session,
                         RedirectAttributes flash) {
        if (!"FINANCE_OFFICER".equals(session.getAttribute("DEMO_ROLE"))) return "access-denied";
        boolean saved = store.reviewClaim(id, decision, reason, String.valueOf(session.getAttribute("DEMO_USER_NAME")));
        flash.addFlashAttribute("message", saved ? "Claim review saved." : "Review failed. Rejections need a reason.");
        return "redirect:/claims/review";
    }
}
