package com.etiqa.emoney.reconciliation;

import com.etiqa.emoney.demo.DemoViewData;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
// M8 Reconciliation view routes; matching is not implemented yet.
public class ReconciliationController {
    private final DemoViewData data;

    public ReconciliationController(DemoViewData data) { this.data = data; }

    @GetMapping("/reconciliation") public String console() { return "reconciliation-console"; }
    @PostMapping("/reconciliation/runs") public String run() { return "redirect:/reconciliation/runs/301"; }
    @GetMapping("/reconciliation/runs/{runId}") public String result(@PathVariable Long runId, Model model) {
        model.addAttribute("runId", runId);
        model.addAttribute("reconciliationRows", data.reconciliationRows());
        return "reconciliation-result";
    }
}
