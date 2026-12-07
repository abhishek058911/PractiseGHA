package com.example.loginapp.controller;

import java.security.Principal;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.loginapp.dto.RegistrationForm;

import jakarta.validation.Valid;

/**
 * Handles the "Create account" page. New users are stored in the same
 * UserDetailsManager that Spring Security uses for login, so a freshly
 * registered user can sign in immediately.
 */
@Controller
public class RegistrationController {

    private final UserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(UserDetailsManager userDetailsManager, PasswordEncoder passwordEncoder) {
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String registerPage(Model model, Principal principal) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult result) {

        if (form.getPassword() != null && form.getConfirmPassword() != null
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }

        if (form.getUsername() != null && !form.getUsername().isBlank()
                && userDetailsManager.userExists(form.getUsername().trim())) {
            result.rejectValue("username", "duplicate", "That username is already taken");
        }

        if (result.hasErrors()) {
            return "register";
        }

        UserDetails user = User.builder()
                .username(form.getUsername().trim())
                .password(passwordEncoder.encode(form.getPassword()))
                .roles("USER")
                .build();
        userDetailsManager.createUser(user);

        return "redirect:/login?registered=true";
    }
}
