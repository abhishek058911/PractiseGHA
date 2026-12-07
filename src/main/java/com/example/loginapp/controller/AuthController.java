package com.example.loginapp.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.loginapp.dto.LoginForm;

@Controller
public class AuthController {

    @GetMapping("/")
    public String home(Principal principal) {
        return principal != null ? "redirect:/dashboard" : "redirect:/login";
    }

    /**
     * Renders the login page. The authentication POST itself is handled by Spring Security
     * (loginProcessingUrl = /login). On failure, LoginFailureHandler redirects back here
     * with ?error=<reason>&username=<typed name>.
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "registered", required = false) String registered,
                            @RequestParam(value = "username", required = false) String username,
                            Model model,
                            Principal principal) {

        if (principal != null) {
            return "redirect:/dashboard";
        }

        LoginForm form = new LoginForm();
        form.setUsername(username);
        model.addAttribute("loginForm", form);

        if (error != null) {
            model.addAttribute("errorMessage", switch (error) {
                case "locked"   -> "This account is locked. Please contact support.";
                case "disabled" -> "This account is disabled. Please contact support.";
                default         -> "Invalid username or password. Please try again.";
            });
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "You have been logged out successfully.");
        }
        if (registered != null) {
            model.addAttribute("logoutMessage", "Account created successfully. You can now sign in.");
        }
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("username", principal.getName());
        return "dashboard";
    }
}
