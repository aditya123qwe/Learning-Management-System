package com.genc.lmsps.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles the root URL "/" by redirecting the browser to the login page.
 *
 * Without this, accessing http://localhost:8075/ would result in a 404
 * because there is no physical index.html in classpath:/static/.
 * The actual HTML files live in the external "frontend/" folder.
 *
 * The JavaScript in login.html (app.js bootstrapAuth) will automatically
 * redirect already-logged-in users to index.html.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // 302 redirect to login.html — app.js will forward to index.html if already logged in
        return "redirect:/login.html";
    }
}

