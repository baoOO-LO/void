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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    @GetMapping("/reinvest/history") public String history(jakarta.servlet.http.HttpSession session, Model model) {
        String customer=String.valueOf(session.getAttribute("DEMO_USER_NAME"));
        model.addAttribute("orders",store.customerOrders(customer)); return "reinvest-history";
    }
    @GetMapping("/compliance/orders/{orderId}/materials") public String materials(@PathVariable Long orderId, HttpSession session, Model model) {
        Object role=session.getAttribute("DEMO_ROLE"); if(!"FINANCE_OFFICER".equals(role)&&!"COMPLIANCE_OFFICER".equals(role)) return "access-denied";
        model.addAttribute("order",store.order(orderId)); model.addAttribute("materials",java.util.List.of("Identity document (demo placeholder)","Product application form (demo placeholder)"));
        return "submitted-materials";
    }
    @GetMapping("/reinvest/new") public String form(@RequestParam(required = false) Long productId, Model model) {
        model.addAttribute("productId", productId == null ? 1L : productId);
        model.addAttribute("products", data.products());
        model.addAttribute("availableBalance",String.format(java.util.Locale.ROOT,"RM %.2f",store.balance()));
        return "reinvest-form";
    }
    @PostMapping("/reinvest") public String purchase(
            @RequestParam(defaultValue = "1") Long productId, HttpSession session, RedirectAttributes flash) {
        if (!"CUSTOMER".equals(session.getAttribute("DEMO_ROLE"))) return "redirect:/login";
        long orderId = store.submitOrder(String.valueOf(session.getAttribute("DEMO_USER_NAME")),
                productId, data.products());
        if(orderId<0){ flash.addFlashAttribute("message",orderId==-1?"Insufficient available eMoney balance.":"You already have an active policy for this product."); return "redirect:/reinvest/new?productId="+productId; }
        return "redirect:/reinvest/" + orderId;
    }
    @GetMapping("/reinvest/{policyId}") public String confirmation(@PathVariable Long policyId, Model model) {
        model.addAttribute("policyId", policyId);
        model.addAttribute("order", store.order(policyId));
        return "reinvest-confirm";
    }
}
