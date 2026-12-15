package com.etiqa.emoney;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
class MvcViewsTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void contractPagesRenderThroughSpringMvc() throws Exception {
        for (String path : List.of(
                "/login", "/register", "/home", "/terms", "/admin/users",
                "/compliance/reports", "/compliance/audit-logs", "/wallet",
                "/wallet/transactions", "/wallet/withdrawals/new", "/wallet/withdrawals/5001",
                "/payouts", "/payouts/1001", "/simulator", "/reconciliation",
                "/reconciliation/runs/301", "/products", "/reinvest/new?productId=1",
                "/reinvest/701", "/notifications")) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
    }

    @Test
    void classroomReviewFlowUpdatesRequestNotificationAndAuditTrail() throws Exception {
        MvcResult customerLogin = mvc.perform(post("/login").param("role", "CUSTOMER").with(csrf()))
                .andExpect(redirectedUrl("/home")).andReturn();
        MockHttpSession customerSession = (MockHttpSession) customerLogin.getRequest().getSession(false);

        mvc.perform(post("/reinvest").session(customerSession).param("productId", "1").with(csrf()))
                .andExpect(redirectedUrl("/reinvest/702"));

        MvcResult reviewerLogin = mvc.perform(post("/login").param("role", "COMPLIANCE_OFFICER").with(csrf()))
                .andExpect(redirectedUrl("/home")).andReturn();
        MockHttpSession reviewerSession = (MockHttpSession) reviewerLogin.getRequest().getSession(false);

        mvc.perform(post("/compliance/reports").session(reviewerSession)
                        .param("orderId", "702").param("decision", "REJECTED")
                        .param("reason", "Missing supporting documents").with(csrf()))
                .andExpect(redirectedUrl("/compliance/reports"));

        mvc.perform(post("/compliance/reports").session(reviewerSession)
                        .param("orderId", "701").param("decision", "APPROVED")
                        .param("reason", "").with(csrf()))
                .andExpect(redirectedUrl("/compliance/reports"));

        mvc.perform(get("/reinvest/702").session(customerSession))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("REJECTED")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Missing supporting documents")));
        mvc.perform(get("/notifications").session(customerSession))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Missing supporting documents")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Order 701 was approved")));
        mvc.perform(get("/reinvest/701").session(customerSession))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("APPROVED")));
        mvc.perform(get("/compliance/audit-logs").session(reviewerSession))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("REINVESTMENT_REJECTED")));
    }

    @Test
    void adminRoleChangeIsReflectedAndAudited() throws Exception {
        MvcResult login = mvc.perform(post("/login").param("role", "SYSTEM_ADMIN").with(csrf()))
                .andExpect(redirectedUrl("/home")).andReturn();
        MockHttpSession adminSession = (MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(post("/admin/users/2/role").session(adminSession).param("role", "CUSTOMER").with(csrf()))
                .andExpect(redirectedUrl("/admin/users"));
        mvc.perform(get("/admin/users").session(adminSession))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("CUSTOMER")));
        mvc.perform(get("/compliance/audit-logs").session(adminSession))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("ROLE_CHANGE")));
    }

    @Test
    void rootRedirectsToHome() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/home"));
    }
}

