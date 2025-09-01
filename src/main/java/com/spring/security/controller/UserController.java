package com.spring.security.controller;


import com.spring.security.model.User;
import com.spring.security.model.Role;
import com.spring.security.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
@Log4j2
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @GetMapping
    public String listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search,
            Model model) {

        log.info("Listing users - Page: {}, Size: {}, Sort: {}, Direction: {}, Search: {}",
                page, size, sort, direction, search);

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ?
                Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<User> userPage;
        if (search != null && !search.trim().isEmpty()) {
            userPage = userService.searchUsers(search.trim(), pageable);
            model.addAttribute("search", search);
        } else {
            userPage = userService.getAllUsers(pageable);
        }

        model.addAttribute("users", userPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", userPage.getTotalPages());
        model.addAttribute("totalElements", userPage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);

        // Statistics
        model.addAttribute("totalUsers", userService.getTotalUsers());
        model.addAttribute("enabledUsers", userService.getEnabledUsersCount());
        model.addAttribute("disabledUsers", userService.getDisabledUsersCount());

        return "list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        log.info("Showing user creation form");
        model.addAttribute("user", new User());
        model.addAttribute("roles", Arrays.asList(Role.values()));
        model.addAttribute("formAction", "create");
        return "form";
    }

    @PostMapping("/new")
    public String createUser(@Valid @ModelAttribute User user,
                             BindingResult bindingResult,
                             @RequestParam(required = false) List<String> roles,
                             Model model,
                             RedirectAttributes redirectAttributes) {

        log.info("Creating new user: {}", user.getUsername());

        if (bindingResult.hasErrors()) {
            log.error("Validation errors in user creation: {}", bindingResult.getAllErrors());
            model.addAttribute("roles", Arrays.asList(Role.values()));
            model.addAttribute("formAction", "create");
            return "form";
        }

        try {
            // Set roles
            if (roles != null && !roles.isEmpty()) {
                user.setRoles(new HashSet<>());
                roles.forEach(roleName -> {
                    try {
                        user.addRole(Role.valueOf(roleName));
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid role: {}", roleName);
                    }
                });
            }

            userService.createUser(user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User '" + user.getUsername() + "' created successfully!");
            return "redirect:/users";

        } catch (Exception e) {
            log.error("Error creating user: {}", e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", Arrays.asList(Role.values()));
            model.addAttribute("formAction", "create");
            return "form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        log.info("Showing edit form for user id: {}", id);

        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "User not found!");
            return "redirect:/users";
        }

        User user = userOpt.get();
        // Clear password for security
        user.setPassword("");

        model.addAttribute("user", user);
        model.addAttribute("roles", Arrays.asList(Role.values()));
        model.addAttribute("formAction", "edit");
        return "form";
    }

    @PostMapping("/{id}/edit")
    public String updateUser(@PathVariable Long id,
                             @Valid @ModelAttribute User user,
                             BindingResult bindingResult,
                             @RequestParam(required = false) List<String> roles,
                             Model model,
                             RedirectAttributes redirectAttributes) {

        log.info("Updating user id: {}", id);
        user.setId(id);

        if (bindingResult.hasErrors()) {
            log.error("Validation errors in user update: {}", bindingResult.getAllErrors());
            model.addAttribute("roles", Arrays.asList(Role.values()));
            model.addAttribute("formAction", "edit");
            return "form";
        }

        try {
            // Set roles
            if (roles != null && !roles.isEmpty()) {
                user.setRoles(new HashSet<>());
                roles.forEach(roleName -> {
                    try {
                        user.addRole(Role.valueOf(roleName));
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid role: {}", roleName);
                    }
                });
            }

            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User '" + user.getUsername() + "' updated successfully!");
            return "redirect:/users";

        } catch (Exception e) {
            log.error("Error updating user: {}", e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", Arrays.asList(Role.values()));
            model.addAttribute("formAction", "edit");
            return "form";
        }
    }

    @GetMapping("/{id}/view")
    public String viewUser(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        log.info("Viewing user details for id: {}", id);

        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "User not found!");
            return "redirect:/users";
        }

        model.addAttribute("user", userOpt.get());
        return "view";
    }

    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Deleting user id: {}", id);

        try {
            Optional<User> userOpt = userService.getUserById(id);
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "User not found!");
                return "redirect:/users";
            }

            String username = userOpt.get().getUsername();
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User '" + username + "' deleted successfully!");

        } catch (Exception e) {
            log.error("Error deleting user: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error deleting user: " + e.getMessage());
        }

        return "redirect:/users";
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Toggling status for user id: {}", id);

        try {
            Optional<User> userOpt = userService.getUserById(id);
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "User not found!");
                return "redirect:/users";
            }

            User user = userOpt.get();
            if (user.isEnabled()) {
                userService.disableUser(id);
                redirectAttributes.addFlashAttribute("successMessage",
                        "User '" + user.getUsername() + "' disabled successfully!");
            } else {
                userService.enableUser(id);
                redirectAttributes.addFlashAttribute("successMessage",
                        "User '" + user.getUsername() + "' enabled successfully!");
            }

        } catch (Exception e) {
            log.error("Error toggling user status: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error updating user status: " + e.getMessage());
        }

        return "redirect:/users";
    }
}
