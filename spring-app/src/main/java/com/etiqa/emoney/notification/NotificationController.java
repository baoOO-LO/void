package com.etiqa.emoney.notification;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.etiqa.emoney.demo.DemoWorkflowStore;

@Controller
// M7 displays messages created by the in-memory reinvestment review demo.
public class NotificationController {
    private final DemoWorkflowStore store;

    public NotificationController(DemoWorkflowStore store) { this.store = store; }

    @GetMapping("/dashboard") public String dashboard(Model model) {
        model.addAttribute("availableBalance",String.format(java.util.Locale.ROOT,"RM %.2f",store.balance()));
        model.addAttribute("transactions",store.transactions()); model.addAttribute("notifications",store.notifications()); return "personal-dashboard";
    }

    @GetMapping("/notifications") public String notifications(Model model) {
        model.addAttribute("notifications", store.notifications());
        model.addAttribute("notificationsEnabled",store.notificationsEnabled());
        return "notifications";
    }
    @PostMapping("/notifications/preferences")
    public String preference(@RequestParam(defaultValue = "false") boolean enabled) {
        store.notificationsEnabled(enabled);
        return "redirect:/notifications";
    }
}
