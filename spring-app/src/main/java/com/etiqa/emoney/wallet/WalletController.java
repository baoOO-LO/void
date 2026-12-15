package com.etiqa.emoney.wallet;

import com.etiqa.emoney.demo.DemoViewData;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
// M2 eWallet view routes; balance and transaction values are placeholders.
public class WalletController {
    private final DemoViewData data;
    private final com.etiqa.emoney.demo.DemoWorkflowStore store;

    public WalletController(DemoViewData data, com.etiqa.emoney.demo.DemoWorkflowStore store) { this.data = data; this.store=store; }

    @GetMapping("/wallet") public String dashboard(Model model) {
        model.addAttribute("availableBalance", String.format(java.util.Locale.ROOT,"RM %.2f",store.balance()));
        model.addAttribute("transactions", store.transactions());
        return "wallet-dashboard";
    }
    @GetMapping("/wallet/transactions") public String transactions(Model model) {
        model.addAttribute("transactions", store.transactions());
        return "wallet-transactions";
    }
    @GetMapping("/wallet/withdrawals/new") public String withdrawalForm(Model model, HttpSession session) { model.addAttribute("availableBalance",String.format(java.util.Locale.ROOT,"RM %.2f",store.balance())); return "withdrawal-form"; }
    @PostMapping("/wallet/withdrawals") public String requestWithdrawal(@RequestParam double amount, @RequestParam String bankAccountId, HttpSession session, RedirectAttributes flash) {
        if (!"CUSTOMER".equals(session.getAttribute("DEMO_ROLE"))) { flash.addFlashAttribute("message","Customer role required."); return "redirect:/wallet/withdrawals/new"; }
        Long id=store.withdraw(amount,bankAccountId,String.valueOf(session.getAttribute("DEMO_USER_NAME")));
        if(id==null){ flash.addFlashAttribute("message","Withdrawal failed validation: check available balance, RM10 minimum and RM5,000 daily limit."); return "redirect:/wallet/withdrawals/new"; }
        return "redirect:/wallet/withdrawals/"+id;
    }
    @GetMapping("/wallet/withdrawals/{id}") public String withdrawalResult(@PathVariable Long id, Model model) {
        model.addAttribute("withdrawalId", id);
        model.addAttribute("withdrawal",store.withdrawal(id));
        return "withdrawal-result";
    }
}
