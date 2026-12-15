package com.etiqa.emoney.wallet;

import com.etiqa.emoney.demo.DemoViewData;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
// M2 eWallet view routes; balance and transaction values are placeholders.
public class WalletController {
    private final DemoViewData data;

    public WalletController(DemoViewData data) { this.data = data; }

    @GetMapping("/wallet") public String dashboard(Model model) {
        model.addAttribute("availableBalance", "RM 1,250.00");
        model.addAttribute("transactions", data.transactions());
        return "wallet-dashboard";
    }
    @GetMapping("/wallet/transactions") public String transactions(Model model) {
        model.addAttribute("transactions", data.transactions());
        return "wallet-transactions";
    }
    @GetMapping("/wallet/withdrawals/new") public String withdrawalForm() { return "withdrawal-form"; }
    @PostMapping("/wallet/withdrawals") public String requestWithdrawal() { return "redirect:/wallet/withdrawals/5001"; }
    @GetMapping("/wallet/withdrawals/{id}") public String withdrawalResult(@PathVariable Long id, Model model) {
        model.addAttribute("withdrawalId", id);
        return "withdrawal-result";
    }
}
