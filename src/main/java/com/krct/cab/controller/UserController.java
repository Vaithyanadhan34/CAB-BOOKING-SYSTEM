package com.krct.cab.controller;
import com.krct.cab.config.FareConfig;
import com.krct.cab.dto.UserRegisterForm;
import com.krct.cab.model.User;
import com.krct.cab.service.DriverService;
import com.krct.cab.service.RideService;
import com.krct.cab.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class UserController {
    private final UserService userService;
    private final DriverService driverService;
    private final RideService rideService;
    private final FareConfig fareConfig;

    public UserController(UserService userService, DriverService driverService, RideService rideService, FareConfig fareConfig) {
        this.userService = userService;
        this.driverService = driverService;
        this.rideService = rideService;
        this.fareConfig = fareConfig;
    }

    @GetMapping("/register")
    public String registerForm() { return "register"; }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute UserRegisterForm form, BindingResult result, RedirectAttributes redirectAttributes) {
        if(result.hasErrors()) {
            redirectAttributes.addFlashAttribute("danger", "Invalid data");
            return "redirect:/register";
        }
        if (userService.findByEmail(form.getEmail()) != null) {
            redirectAttributes.addFlashAttribute("danger", "Email already registered");
            return "redirect:/register";
        }
        userService.registerUser(form.getName(), form.getEmail(), form.getPassword(), form.getPhone());
        redirectAttributes.addFlashAttribute("success", "Registered! Please log in.");
        return "redirect:/user_login";
    }

    @GetMapping("/user_login")
    public String loginForm() { return "user_login"; }

    @PostMapping("/user_login")
    public String loginSubmit(@RequestParam String email, @RequestParam String password, HttpSession session, RedirectAttributes redirectAttributes) {
        User u = userService.findByEmail(email);
        if (userService.checkPassword(u, password)) {
            session.setAttribute("user_id", u.getId());
            session.setAttribute("user_name", u.getName());
            return "redirect:/user_dashboard";
        }
        redirectAttributes.addFlashAttribute("danger", "Invalid credentials");
        return "redirect:/user_login";
    }

    @GetMapping("/user_logout")
    public String userLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/user_dashboard")
    public String userDashboard(HttpSession session, Model model) {
        Integer uid = (Integer) session.getAttribute("user_id");
        User u = userService.findById(uid);
        model.addAttribute("wallet", u.getWallet());
        model.addAttribute("fares", fareConfig.fares);
        Map<String, String> avail = driverService.findAvailable().stream().collect(Collectors.toMap(d->d.getLocation(), d->d.getName(), (v1,v2)->v1));
        model.addAttribute("avail", avail);
        return "user_dashboard";
    }

    @PostMapping("/user_dashboard")
    public String userDashboardPost(@RequestParam String pickup, @RequestParam String time, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer uid = (Integer) session.getAttribute("user_id");
        Integer fare = fareConfig.fares.get(pickup);
        if (fare == null) {
            redirectAttributes.addFlashAttribute("danger", "Unknown pickup location.");
            return "redirect:/user_dashboard";
        }
        LocalDateTime ldt = LocalDateTime.parse(time);
        rideService.requestRide(uid, pickup, ldt, fare);
        redirectAttributes.addFlashAttribute("info", "Requested ride for ₹" + fare + ".");
        return "redirect:/user_history";
    }

    @GetMapping("/user_history")
    public String userHistory(HttpSession session, Model model) {
        Integer uid = (Integer) session.getAttribute("user_id");
        model.addAttribute("wallet", userService.findById(uid).getWallet());
        model.addAttribute("rides", rideService.getUserHistory(uid));
        return "user_history";
    }

    @PostMapping("/user_complete/{id}")
    public String userComplete(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer uid = (Integer) session.getAttribute("user_id");
        if (rideService.userCompleteRide(id, uid)) {
            redirectAttributes.addFlashAttribute("success", "Ride completed.");
        }
        return "redirect:/user_history";
    }

    @PostMapping("/user_cancel/{id}")
    public String userCancel(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer uid = (Integer) session.getAttribute("user_id");
        Integer refund = rideService.userCancelRide(id, uid);
        if (refund == -1) {
            redirectAttributes.addFlashAttribute("danger", "Cannot cancel.");
        } else {
            redirectAttributes.addFlashAttribute("info", "Cancelled. ₹" + refund + " refunded.");
        }
        return "redirect:/user_history";
    }
}
