package ru.ignatab.bcs.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Контроллер для отображения главной страницы веб-приложения.
 * <p>
 * Добавляет в модель данные для демонстрационного входа и ссылку на Swagger UI.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("defaultLogin", "admin@example.com");
        model.addAttribute("defaultPassword", "Admin_123");
        model.addAttribute("swaggerUrl", "/swagger-ui/index.html");

        return "home";
    }
}