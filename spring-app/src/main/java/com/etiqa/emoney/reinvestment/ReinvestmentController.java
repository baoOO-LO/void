package com.etiqa.emoney.reinvestment;

import com.etiqa.emoney.demo.DemoViewData;
import com.etiqa.emoney.demo.DemoWorkflowStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
// M3 classroom flow: submit a demo request and send it for officer review.
public class ReinvestmentController {
    private final DemoViewData data;
    private final DemoWorkflowStore store;

    public ReinvestmentController(DemoViewData data, DemoWorkflowStore store) {
        this.data = data;
        this.store = store;
    }

    @GetMapping("/products") public String products(Model model) {
        model.addAttribute("products", data.products());
        return "product-list";
    }
    @GetMapping("/reinvest/new") public String form(@RequestParam(required = false) Long productId, Model model) {
        model.addAttribute("productId", productId == null ? 1L : productId);
        model.addAttribute("products", data.products());
        return "reinvest-form";
    }
    @PostMapping("/reinvest") public String purchase(
            @RequestParam(defaultValue = "1") Long productId, HttpSession session) {
        if (!"CUSTOMER".equals(session.getAttribute("DEMO_ROLE"))) return "redirect:/login";
        long orderId = store.submitOrder(String.valueOf(session.getAttribute("DEMO_USER_NAME")),
                productId, data.products());
        return "redirect:/reinvest/" + orderId;
    }
    @GetMapping("/reinvest/{policyId}") public String confirmation(@PathVariable Long policyId, Model model) {
        model.addAttribute("policyId", policyId);
        model.addAttribute("order", store.order(policyId));
        return "reinvest-confirm";
    }
}
