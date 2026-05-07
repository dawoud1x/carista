package com.carista.controller;

import com.carista.model.*;
import com.carista.service.CarService;
import com.carista.service.ReservationService;
import com.carista.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CarService carService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    private boolean isAdmin(HttpSession session) {
        User u = getLoggedInUser(session);
        return u != null && u.getRole() == Role.ADMIN;
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("totalCars", carService.getAllCars().size());
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalReservations", reservationService.getAllReservations().size());
        return "admin/home";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        return "admin/profile";
    }

    @GetMapping("/cars")
    public String cars(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("cars", carService.getAllCars());
        return "admin/cars";
    }

    @GetMapping("/cars/add")
    public String addCarPage(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("car", new Car());
        return "admin/car-form";
    }

    @PostMapping("/cars/add")
    public String addCar(@Valid @ModelAttribute("car") Car car, BindingResult result,
                         HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        if (result.hasErrors()) {
            model.addAttribute("user", getLoggedInUser(session));
            return "admin/car-form";
        }
        carService.save(car);
        return "redirect:/admin/cars?success=added";
    }

    @GetMapping("/cars/edit/{id}")
    public String editCarPage(@PathVariable Long id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        Optional<Car> car = carService.findById(id);
        if (car.isEmpty()) return "redirect:/admin/cars";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("car", car.get());
        model.addAttribute("editing", true);
        return "admin/car-form";
    }

    @PostMapping("/cars/edit/{id}")
    public String editCar(@PathVariable Long id,
                          @Valid @ModelAttribute("car") Car car,
                          BindingResult result,
                          HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        if (result.hasErrors()) {
            model.addAttribute("user", getLoggedInUser(session));
            model.addAttribute("editing", true);
            return "admin/car-form";
        }
        car.setId(id);
        carService.save(car);
        return "redirect:/admin/cars?success=updated";
    }

    @PostMapping("/cars/delete/{id}")
    public String deleteCar(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        carService.delete(id);
        return "redirect:/admin/cars?success=deleted";
    }

    @GetMapping("/users")
    public String users(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        User currentAdmin = getLoggedInUser(session);
        if (currentAdmin.getId().equals(id)) {
            return "redirect:/admin/users?error=self";
        }
        userService.deleteUser(id);
        return "redirect:/admin/users?success=deleted";
    }

    @GetMapping("/reservations")
    public String reservations(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("reservations", reservationService.getAllReservations());
        return "admin/reservations";
    }

    @PostMapping("/reservations/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        reservationService.updateStatus(id, ReservationStatus.valueOf(status));
        return "redirect:/admin/reservations?success=updated";
    }
}
