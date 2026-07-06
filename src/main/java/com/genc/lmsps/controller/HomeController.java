package com.genc.lmsps.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // 302 redirect to login.html — app.js will forward to index.html if already logged in
        return "redirect:/login.html";
    }
}

