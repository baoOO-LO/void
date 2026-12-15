package com.etiqa.emoney.security;

import com.etiqa.emoney.demo.DemoViewData;
import com.etiqa.emoney.demo.DemoWorkflowStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
// Classroom role switching only; replace this with the agreed real M5 login/session rules.
public class LoginController {
    private final DemoViewData data;
    private final DemoWorkflowStore store;

    public LoginController(DemoViewData data, DemoWorkflowStore store) {
        this.data = data;
        this.store = store;
    }

    @GetMapping("/login") public String login(Model model) {
        model.addAttribute("demoUsers", store.users());
        return "login";
    }

    @PostMapping("/login") public String submitLogin(
            @RequestParam(defaultValue = "CUSTOMER") String role,
            HttpSession session, RedirectAttributes flash) {
        Map<String, Object> user = store.userForRole(role);
        if (user == null) {
            flash.addFlashAttribute("message", "Please choose one of the demo roles.");
            return "redirect:/login";
        }
        session.setAttribute("CURRENT_USER_ID", user.get("id"));
        session.setAttribute("DEMO_ROLE", user.get("role"));
        session.setAttribute("DEMO_USER_NAME", user.get("name"));
        store.recordAudit(String.valueOf(user.get("name")), "DEMO_ROLE_SELECTED", role, "SUCCESS");
        return "redirect:/home";
    }

    @GetMapping("/register") public String register() { return "register"; }
    @PostMapping("/register") public String submitRegistration() { return "redirect:/login"; }
    @PostMapping("/logout") public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
    @GetMapping("/home") public String home(HttpSession session, Model model) {
        model.addAttribute("currentDemoRole", session.getAttribute("DEMO_ROLE"));
        model.addAttribute("currentDemoUser", session.getAttribute("DEMO_USER_NAME"));
        return "home";
    }
    @GetMapping("/terms") public String terms() { return "terms"; }
    @GetMapping("/admin/users") public String users(Model model, HttpSession session) {
        model.addAttribute("users", store.users());
        model.addAttribute("canManageRoles", "SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE")));
        return "admin-users";
    }
    @PostMapping("/admin/users/{id}/role") public String updateRole(
            @PathVariable Long id, @RequestParam String role,
            HttpSession session, RedirectAttributes flash) {
        if (!"SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE"))) {
            flash.addFlashAttribute("message", "Select the System Administrator demo role before changing roles.");
            return "redirect:/login";
        }
        String actor = String.valueOf(session.getAttribute("DEMO_USER_NAME"));
        boolean updated = store.updateRole(id, role);
        store.recordAudit(actor, "ROLE_CHANGE", "User " + id, updated ? role : "FAILED");
        flash.addFlashAttribute("message", updated ? "Demo role updated." : "User or role was not valid.");
        return "redirect:/admin/users";
    }
}
