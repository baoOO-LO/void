package com.etiqa.emoney.reconciliation;

import com.etiqa.emoney.demo.DemoViewData;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
// M8 Reconciliation view routes; matching is not implemented yet.
public class ReconciliationController {
    private final DemoViewData data;

    private final com.etiqa.emoney.demo.DemoWorkflowStore store;
    public ReconciliationController(DemoViewData data, com.etiqa.emoney.demo.DemoWorkflowStore store) { this.data=data; this.store=store; }
    @GetMapping("/reconciliation") public String console(Model model) { model.addAttribute("exceptions",store.reconciliationRows().stream().filter(r -> !"MATCHED".equals(r.get("status"))).toList()); return "reconciliation-console"; }
    @PostMapping("/reconciliation/runs") public String run(HttpSession session, RedirectAttributes flash) {
        if (!"FINANCE_OFFICER".equals(session.getAttribute("DEMO_ROLE"))) { flash.addFlashAttribute("message","Finance Officer role required."); return "redirect:/reconciliation"; }
        store.reconcile(); return "redirect:/reconciliation/runs/301";
    }
    @GetMapping("/reconciliation/runs/{runId}") public String result(@PathVariable Long runId, Model model) {
        model.addAttribute("runId", runId);
        model.addAttribute("reconciliationRows", store.reconciliationRows());
        return "reconciliation-result";
    }
}
