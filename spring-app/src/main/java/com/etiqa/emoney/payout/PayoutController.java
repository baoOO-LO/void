package com.etiqa.emoney.payout;

import com.etiqa.emoney.demo.DemoViewData;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
// M1 Payout Disbursement view routes; no gateway calls are performed here.
public class PayoutController {
    private final DemoViewData data;

    public PayoutController(DemoViewData data) { this.data = data; }

    @GetMapping("/payouts") public String payouts(Model model) { model.addAttribute("payouts", data.payouts()); return "payout-list"; }
    @PostMapping("/payouts/{id}/disburse") public String disburse(@PathVariable Long id) { return "redirect:/payouts/" + id; }
    @PostMapping("/payouts/{id}/retry") public String retry(@PathVariable Long id) { return "redirect:/payouts/" + id; }
    @GetMapping("/payouts/{id}") public String result(@PathVariable Long id, Model model) {
        model.addAttribute("payoutId", id);
        model.addAttribute("attempts", data.attempts());
        return "payout-result";
    }
}
