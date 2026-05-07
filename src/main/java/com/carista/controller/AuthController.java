package com.carista.controller;

import com.carista.model.Role;
import com.carista.model.User;
import com.carista.service.AsyncLogService;
import com.carista.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

    @Autowired
    private AsyncLogService asyncLogService;

    @GetMapping("/")
    public String index(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            return user.getRole() == Role.ADMIN ? "redirect:/admin/home" : "redirect:/user/home";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, HttpServletRequest request, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            return user.getRole() == Role.ADMIN ? "redirect:/admin/home" : "redirect:/user/home";
        }

        // Read "Remember Me" cookie and pre-fill email
        String rememberedEmail = "";
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("rememberedEmail".equals(cookie.getName())) {
                    rememberedEmail = cookie.getValue();
                    break;
                }
            }
        }

        model.addAttribute("rememberedEmail", rememberedEmail);
        model.addAttribute("user", new User());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        @RequestParam(required = false) String rememberMe,
                        HttpSession session,
                        HttpServletResponse response,
                        Model model) {
        if (email.isBlank() || password.isBlank()) {
            model.addAttribute("error", "Email and password are required");
            model.addAttribute("rememberedEmail", "");
            model.addAttribute("user", new User());
            return "auth/login";
        }

        var userOpt = userService.login(email, password);
        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Invalid email or password");
            model.addAttribute("rememberedEmail", "");
            model.addAttribute("user", new User());
            return "auth/login";
        }

        User loggedIn = userOpt.get();
        session.setAttribute("loggedInUser", loggedIn);

        // Handle "Remember Me" cookie
        if ("on".equals(rememberMe)) {
            Cookie cookie = new Cookie("rememberedEmail", email);
            cookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
            cookie.setPath("/");
            response.addCookie(cookie);
        } else {
            // Clear the cookie if unchecked
            Cookie cookie = new Cookie("rememberedEmail", "");
            cookie.setMaxAge(0);
            cookie.setPath("/");
            response.addCookie(cookie);
        }

        // Log login asynchronously in a background thread
        asyncLogService.logLogin(loggedIn.getEmail(), loggedIn.getRole().name());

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
