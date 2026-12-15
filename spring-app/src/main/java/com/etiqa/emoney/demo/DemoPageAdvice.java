package com.etiqa.emoney.demo;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class DemoPageAdvice {
    @ModelAttribute("demoMode")
    public boolean demoMode() {
        return true;
    }
}
