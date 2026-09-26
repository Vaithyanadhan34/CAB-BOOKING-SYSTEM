package com.krct.cab.controller;
import com.krct.cab.dto.DriverAddForm;
import com.krct.cab.service.DriverService;
import com.krct.cab.service.RideService;
import com.krct.cab.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {
    private final UserService userService;
    private final DriverService driverService;
    private final RideService rideService;
    
    @Value("${app.admin.username}")
    private String adminUser;
    @Value("${app.admin.password}")
    private String adminPass;

    public AdminController(UserService userService, DriverService driverService, RideService rideService) {
        this.userService = userService;
        this.driverService = driverService;
        this.rideService = rideService;
    }

    @GetMapping("/admin_login")
    public String loginForm() { return "admin_login"; }

    @PostMapping("/admin_login")
    public String loginSubmit(@RequestParam String username, @RequestParam String password, HttpSession session, RedirectAttributes redirectAttributes) {
        if (adminUser.equals(username) && adminPass.equals(password)) {
            session.setAttribute("admin", true);
            return "redirect:/admin_dashboard";
        }
        redirectAttributes.addFlashAttribute("danger", "Invalid admin");
        return "redirect:/admin_login";
    }

    @GetMapping("/admin_dashboard")
    public String dashboard(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("drivers", driverService.findAll());
        model.addAttribute("rides", rideService.getAllRides());
        model.addAttribute("driverForm", new DriverAddForm());
        return "admin_dashboard";
    }

    @PostMapping("/admin_dashboard")
    public String dashboardPost(@RequestParam(required=false) String update_user,
                                @RequestParam(required=false) String add_driver,
                                @RequestParam(required=false) Integer u_id,
                                @RequestParam(required=false) String u_name,
                                @RequestParam(required=false) String u_email,
                                @RequestParam(required=false) String u_phone,
                                @Valid @ModelAttribute DriverAddForm dForm, BindingResult dResult,
                                RedirectAttributes redirectAttributes) {
        if (update_user != null) {
            if (userService.updateUser(u_id, u_name, u_email, u_phone)) {
                redirectAttributes.addFlashAttribute("success", "User updated");
            } else {
                redirectAttributes.addFlashAttribute("danger", "Unable to update user. Email may already be in use.");
            }
        }
        if (add_driver != null) {
            if(!dResult.hasErrors()){
                if (driverService.addDriver(dForm.getName(), dForm.getPhone(), dForm.getLocation())) {
                    redirectAttributes.addFlashAttribute("success", "Driver added");
                } else {
                    redirectAttributes.addFlashAttribute("danger", "Driver phone already exists");
                }
            } else {
                redirectAttributes.addFlashAttribute("danger", "Invalid driver data");
            }
        }
        return "redirect:/admin_dashboard";
    }
}
