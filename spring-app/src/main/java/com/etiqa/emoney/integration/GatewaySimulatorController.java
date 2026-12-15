package com.etiqa.emoney.integration;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
// M6 Integration / gateway simulator view routes.
public class GatewaySimulatorController {
    @GetMapping("/simulator") public String simulator() { return "simulator"; }
    @PostMapping("/simulator/scenario") public String saveScenario() { return "redirect:/simulator"; }
}
