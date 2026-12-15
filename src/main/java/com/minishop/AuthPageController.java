package com.minishop;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthPageController {

    @GetMapping("/user/login")
    public String userLogin() {
        return "forward:/login.html";
    }

    @GetMapping("/user/register")
    public String userRegister() {
        return "forward:/user-register.html";
    }

    @GetMapping("/admin/login")
    public String adminLogin() {
        return "forward:/admin-login.html";
    }

    @GetMapping("/admin/register")
    public String adminRegister(HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            return "redirect:/admin/login?registration=admin-required";
        }
        return "forward:/admin-register.html";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            return "redirect:/admin/login";
        }
        return "forward:/admin-dashboard.html";
    }
}
