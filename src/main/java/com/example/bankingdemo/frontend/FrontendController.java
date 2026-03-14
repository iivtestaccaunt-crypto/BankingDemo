package com.example.bankingdemo.frontend;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    @GetMapping("/")
    public String frontend() {
        return "redirect:/frontend/index.html";
    }
}
