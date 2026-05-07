package com.carista.controller;

import com.carista.model.*;
import com.carista.service.AsyncLogService;
import com.carista.service.CarService;
import com.carista.service.ReservationService;
import com.carista.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private CarService carService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    @Autowired
    private AsyncLogService asyncLogService;

    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    private boolean isUser(HttpSession session) {
        User u = getLoggedInUser(session);
        return u != null && u.getRole() == Role.USER;
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        if (!isUser(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("cars", carService.getAvailableCars());
        return "user/home";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        if (!isUser(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        return "user/profile";
    }

    @GetMapping("/cars")
    public String cars(HttpSession session, Model model) {
        if (!isUser(session)) return "redirect:/login";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("cars", carService.getAvailableCars());
        return "user/cars";
    }

    @GetMapping("/cars/{id}")
    public String carDetail(@PathVariable Long id, HttpSession session, Model model) {
        if (!isUser(session)) return "redirect:/login";
        Optional<Car> car = carService.findById(id);
        if (car.isEmpty()) return "redirect:/user/cars";
        model.addAttribute("user", getLoggedInUser(session));
        model.addAttribute("car", car.get());
        return "user/car-detail";
    }

    @PostMapping("/cars/{id}/rent")
    public String rentCar(@PathVariable Long id,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                          HttpSession session, Model model) {
        if (!isUser(session)) return "redirect:/login";

        User user = getLoggedInUser(session);
        Optional<Car> carOpt = carService.findById(id);

        if (carOpt.isEmpty() || !carOpt.get().isAvailable()) {
            return "redirect:/user/cars";
        }

        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            model.addAttribute("user", user);
            model.addAttribute("car", carOpt.get());
            model.addAttribute("error", "Invalid dates. End date must be after start date.");
            return "user/car-detail";
        }

        Reservation reservation = reservationService.rentCar(user, carOpt.get(), startDate, endDate);

        // Log the reservation asynchronously in a background thread
        asyncLogService.logReservation(
                user.getFullName(),
                carOpt.get().getBrand() + " " + carOpt.get().getModel(),
                "RENT",
                reservation.getTotalPrice()
        );

        return "redirect:/user/history?success=rented";
    }

    @PostMapping("/cars/{id}/purchase")
    public String purchaseCar(@PathVariable Long id, HttpSession session) {
        if (!isUser(session)) return "redirect:/login";

        User user = getLoggedInUser(session);
        Optional<Car> carOpt = carService.findById(id);

        if (carOpt.isEmpty() || !carOpt.get().isAvailable()) {
            return "redirect:/user/cars";
        }

        Car car = carOpt.get();
        car.setAvailable(false);
        carService.save(car);

        Reservation reservation = reservationService.purchaseCar(user, car);

        // Log the reservation asynchronously in a background thread
        asyncLogService.logReservation(
                user.getFullName(),
                car.getBrand() + " " + car.getModel(),
                "PURCHASE",
                reservation.getTotalPrice()
        );

        return "redirect:/user/history?success=purchased";
    }

    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        if (!isUser(session)) return "redirect:/login";
        User user = getLoggedInUser(session);
        model.addAttribute("user", user);
        model.addAttribute("reservations", reservationService.getUserHistory(user));
        return "user/history";
    }
}
