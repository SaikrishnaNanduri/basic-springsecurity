package com.spring.security.controller;

import com.spring.security.model.User;
import com.spring.security.model.Role;
import com.spring.security.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout,
                        Model model, Principal principal) {

        // Redirect if user is already authenticated
        if (principal != null) {
            return "redirect:/dashboard";
        }

        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password!");

        }

        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out successfully!");

        }

        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model, Principal principal) {
        // Redirect if user is already authenticated
        if (principal != null) {
            return "redirect:/dashboard";
        }

        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute User user,
                               BindingResult bindingResult,
                               @RequestParam String confirmPassword,
                               Model model,
                               RedirectAttributes redirectAttributes) {



        // Validate password confirmation
        if (!user.getPassword().equals(confirmPassword)) {
            bindingResult.rejectValue("password", "error.password",
                    "Password and confirmation password do not match");
        }

        // Check if username already exists
        if (userService.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "error.username",
                    "Username already exists");
        }

        // Check if email already exists
        if (userService.existsByEmail(user.getEmail())) {
            bindingResult.rejectValue("email", "error.email",
                    "Email already exists");
        }

        if (bindingResult.hasErrors()) {

            return "register";
        }

        try {
            // Set default role for new users
            user.addRole(Role.USER);
            user.setEnabled(true);

            userService.createUser(user);


            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please login with your credentials.");

            return "redirect:/login";

        } catch (Exception e) {

            model.addAttribute("errorMessage", "Registration failed: " + e.getMessage());
            return "register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        if (principal != null) {

            model.addAttribute("username", principal.getName());

            // Add some dashboard statistics
            model.addAttribute("totalUsers", userService.getTotalUsers());
            model.addAttribute("enabledUsers", userService.getEnabledUsersCount());
            model.addAttribute("disabledUsers", userService.getDisabledUsersCount());
        }

        return "dashboard";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model, Principal principal) {
        if (principal != null) {

            model.addAttribute("username", principal.getName());
        }
        return "access-denied";
    }
}
