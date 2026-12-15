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

    @GetMapping("/") public String index() { return "redirect:/login"; }

    @GetMapping("/login") public String login(Model model) {
        model.addAttribute("demoUsers", store.users());
        return "login";
    }

    @PostMapping("/login") public String submitLogin(
            @RequestParam String email, @RequestParam String password,
            HttpSession session, RedirectAttributes flash) {
        Map<String, Object> user = store.authenticate(email,password);
        if (user == null) {
            store.recordAudit(email,"LOGIN_FAILURE","login","FAILURE");
            flash.addFlashAttribute("message", "Email/password is incorrect or the demo account is locked.");
            return "redirect:/login";
        }
        session.setAttribute("CURRENT_USER_ID", user.get("id"));
        session.setAttribute("DEMO_ROLE", user.get("role"));
        session.setAttribute("DEMO_USER_NAME", user.get("name"));
        store.recordAudit(String.valueOf(user.get("name")), "LOGIN_SUCCESS", String.valueOf(user.get("role")), "SUCCESS");
        return "redirect:/home";
    }

    @GetMapping("/register") public String register() { return "register"; }
    @PostMapping("/register") public String submitRegistration(@RequestParam String name, @RequestParam String email, @RequestParam String mobile, @RequestParam String password, @RequestParam String confirmPassword, @RequestParam(required=false) String acceptTerms, RedirectAttributes flash) {
        if (!"on".equals(acceptTerms)) {
            flash.addFlashAttribute("message", "Please accept the User Agreement before registering.");
            return "redirect:/register";
        }
        boolean saved=password.equals(confirmPassword)&&store.registerUser(name,email,mobile,password);
        flash.addFlashAttribute("message",saved?"Customer account created. You can now log in.":"Check the required fields, password rules, confirmation and unique email address.");
        return saved?"redirect:/login":"redirect:/register";
    }
    @PostMapping("/logout") public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
    @GetMapping("/home") public String home(HttpSession session, Model model) {
        if(session.getAttribute("DEMO_ROLE")==null) return "redirect:/login";
        String role=String.valueOf(session.getAttribute("DEMO_ROLE"));
        model.addAttribute("currentDemoRole", role);
        model.addAttribute("currentDemoUser", session.getAttribute("DEMO_USER_NAME"));
        if ("CUSTOMER".equals(role)) {
            model.addAttribute("availableBalance",String.format(java.util.Locale.ROOT,"RM %.2f",store.balance()));
            model.addAttribute("transactions",store.transactions().stream().limit(3).toList());
            model.addAttribute("notifications",store.notifications());
        }
        return "home";
    }
    @GetMapping("/terms") public String terms(Model model) { model.addAttribute("termsVersion",store.termsVersion()); model.addAttribute("effectiveDate","15 Dec 2026"); return "terms"; }
    @GetMapping("/admin/users") public String users(@RequestParam(required=false) String q, Model model, HttpSession session) {
        if(!"SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE"))) return "access-denied";
        var rows=store.users();
        if(q!=null&&!q.isBlank()) { Map<String,Object> found=store.findUser(q.trim()); rows=found==null?java.util.List.of():java.util.List.of(found); }
        model.addAttribute("users", rows); model.addAttribute("query",q);
        model.addAttribute("canManageRoles", "SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE")));
        return "admin-users";
    }
    @PostMapping("/admin/users/{id}/unlock") public String unlock(@PathVariable Long id, HttpSession session, RedirectAttributes flash) {
        boolean admin="SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE"));
        boolean unlocked=admin&&store.unlockUser(id);
        store.recordAudit(String.valueOf(session.getAttribute("DEMO_USER_NAME")),"ACCOUNT_UNLOCK","User "+id,unlocked?"SUCCESS":"DENIED");
        flash.addFlashAttribute("message",unlocked?"Account unlocked.":"Unlock was denied or the account is not locked."); return "redirect:/admin/users";
    }
    @PostMapping("/admin/users/{id}/lock") public String lock(@PathVariable Long id, HttpSession session, RedirectAttributes flash) {
        boolean admin="SYSTEM_ADMIN".equals(session.getAttribute("DEMO_ROLE")); boolean locked=admin&&store.lockUser(id);
        store.recordAudit(String.valueOf(session.getAttribute("DEMO_USER_NAME")),"ACCOUNT_LOCK","User "+id,locked?"SUCCESS":"DENIED");
        flash.addFlashAttribute("message",locked?"Demo account locked.":"Lock was denied."); return "redirect:/admin/users";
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
