package com.carista.controller;

import com.carista.model.Role;
import com.carista.model.User;
import com.carista.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String index(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            return user.getRole() == Role.ADMIN ? "redirect:/admin/home" : "redirect:/user/home";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            return user.getRole() == Role.ADMIN ? "redirect:/admin/home" : "redirect:/user/home";
        }
        model.addAttribute("user", new User());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session, Model model) {
        if (email.isBlank() || password.isBlank()) {
            model.addAttribute("error", "Email and password are required");
            model.addAttribute("user", new User());
            return "auth/login";
        }

        var userOpt = userService.login(email, password);
        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Invalid email or password");
            model.addAttribute("user", new User());
            return "auth/login";
        }

        User loggedIn = userOpt.get();
        session.setAttribute("loggedInUser", loggedIn);
        return loggedIn.getRole() == Role.ADMIN ? "redirect:/admin/home" : "redirect:/user/home";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            return user.getRole() == Role.ADMIN ? "redirect:/admin/home" : "redirect:/user/home";
        }
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult result,
                           @RequestParam String confirmPassword,
                           Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            return "auth/register";
        }
        if (userService.emailExists(user.getEmail())) {
            model.addAttribute("error", "Email already registered");
            return "auth/register";
        }
        userService.register(user);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}
