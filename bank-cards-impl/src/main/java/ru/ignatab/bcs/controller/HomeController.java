package ru.ignatab.bcs.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("defaultLogin", "admin@example.com");
        model.addAttribute("defaultPassword", "admin123");
        model.addAttribute("swaggerUrl", "/swagger-ui/index.html");

        return "home";
    }
}