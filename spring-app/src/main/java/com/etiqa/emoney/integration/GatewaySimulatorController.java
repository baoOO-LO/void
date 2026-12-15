package com.etiqa.emoney.integration;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import com.etiqa.emoney.demo.DemoWorkflowStore;

@Controller
// M6 Integration / gateway simulator view routes.
public class GatewaySimulatorController {
    private final DemoWorkflowStore store;
    public GatewaySimulatorController(DemoWorkflowStore store) { this.store=store; }
    @GetMapping("/simulator") public String simulator(org.springframework.ui.Model model) { model.addAttribute("activeScenario",store.gatewayScenario()); return "simulator"; }
    @GetMapping("/payments/policies") public String paymentPolicy(org.springframework.ui.Model model) {
        model.addAttribute("transactions",store.transactions()); model.addAttribute("lastSync",store.lastSync()); return "payment-policy";
    }
    @PostMapping("/integration/sync") public String sync(HttpSession session, RedirectAttributes flash) {
        if(!"CUSTOMER".equals(session.getAttribute("DEMO_ROLE")) && !"SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE"))) { flash.addFlashAttribute("message","Access denied."); return "redirect:/payments/policies"; }
        flash.addFlashAttribute("message","Demo records synced at "+store.sync(String.valueOf(session.getAttribute("DEMO_USER_NAME")))+"."); return "redirect:/payments/policies";
    }
    @PostMapping("/simulator/scenario") public String saveScenario(@RequestParam String scenarioType, HttpSession session, RedirectAttributes flash) {
        boolean isAdmin="SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE"));
        boolean saved=isAdmin && store.setGatewayScenario(scenarioType);
        flash.addFlashAttribute("message",saved?"Scenario saved and will be used for demo payment requests.":"Only System Admin can save a valid scenario.");
        if(saved) store.recordAudit(String.valueOf(session.getAttribute("DEMO_USER_NAME")),"GATEWAY_SCENARIO",scenarioType,"SUCCESS");
        return "redirect:/simulator";
    }
}
