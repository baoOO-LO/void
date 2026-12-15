package com.etiqa.emoney.demo;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class DemoPageAdvice {
    private final DemoWorkflowStore store;

    public DemoPageAdvice(DemoWorkflowStore store) { this.store = store; }

    @ModelAttribute("currentDemoRole")
    public Object currentDemoRole(HttpSession session) {
        return session.getAttribute("DEMO_ROLE");
    }

    @ModelAttribute("currentDemoUser")
    public Object currentDemoUser(HttpSession session) {
        return session.getAttribute("DEMO_USER_NAME");
    }

    @ModelAttribute("transactionPopup")
    public String transactionPopup(HttpSession session) {
        return "CUSTOMER".equals(session.getAttribute("DEMO_ROLE")) ? store.consumeTransactionPopup() : null;
    }

    @ModelAttribute("demoMode")
    public boolean demoMode() {
        return true;
    }
}
