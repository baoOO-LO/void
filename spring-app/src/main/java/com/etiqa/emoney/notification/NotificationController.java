package com.etiqa.emoney.notification;

import com.etiqa.emoney.demo.DemoWorkflowStore;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
// M7 displays messages created by the in-memory reinvestment review demo.
public class NotificationController {
    private final DemoWorkflowStore store;

    public NotificationController(DemoWorkflowStore store) { this.store = store; }

    @GetMapping("/notifications") public String notifications(Model model) {
        model.addAttribute("notifications", store.notifications());
        return "notifications";
    }
}
