package com.etiqa.emoney.payout;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
// M1 Payout Disbursement view routes; no gateway calls are performed here.
public class PayoutController {
    private final com.etiqa.emoney.demo.DemoWorkflowStore store;

    public PayoutController(com.etiqa.emoney.demo.DemoWorkflowStore store) { this.store = store; }

    @GetMapping("/payouts") public String payouts(Model model) { model.addAttribute("payouts", store.payouts()); return "payout-list"; }
    @PostMapping("/payouts/{id}/disburse") public String disburse(@PathVariable Long id, HttpSession session, RedirectAttributes flash) { return send(id,false,session,flash); }
    @PostMapping("/payouts/{id}/retry") public String retry(@PathVariable Long id, HttpSession session, RedirectAttributes flash) { return send(id,true,session,flash); }
    private String send(Long id, boolean retry, HttpSession session, RedirectAttributes flash) {
        if (!"FINANCE_OFFICER".equals(session.getAttribute("DEMO_ROLE"))) flash.addFlashAttribute("message", "Finance Officer role required.");
        else flash.addFlashAttribute("message", store.payout(id,retry,String.valueOf(session.getAttribute("DEMO_USER_NAME"))) ? "Payout result recorded." : "This payout cannot be sent in its current status.");
        return "redirect:/payouts/"+id;
    }
    @GetMapping("/payouts/{id}") public String result(@PathVariable Long id, Model model) {
        model.addAttribute("payoutId", id);
        model.addAttribute("payout", store.payouts().stream().filter(p -> Long.valueOf(id).equals(p.get("id"))).findFirst().orElse(null));
        return "payout-result";
    }
}
