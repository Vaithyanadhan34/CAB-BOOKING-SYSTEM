package com.krct.cab.controller;
import com.krct.cab.model.Driver;
import com.krct.cab.model.Ride;
import com.krct.cab.service.DriverService;
import com.krct.cab.service.RideService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DriverController {
    private final DriverService driverService;
    private final RideService rideService;

    public DriverController(DriverService driverService, RideService rideService) {
        this.driverService = driverService;
        this.rideService = rideService;
    }

    @GetMapping("/driver_login")
    public String loginForm() { return "driver_login"; }

    @PostMapping("/driver_login")
    public String loginSubmit(@RequestParam String phone, HttpSession session, RedirectAttributes redirectAttributes) {
        Driver d = driverService.findByPhone(phone);
        if (d != null) {
            session.setAttribute("driver_id", d.getId());
            session.setAttribute("driver_name", d.getName());
            return "redirect:/driver_dashboard";
        }
        redirectAttributes.addFlashAttribute("danger", "Driver not found");
        return "redirect:/driver_login";
    }

    @GetMapping("/driver_logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/driver_dashboard")
    public String dashboard(HttpSession session, Model model) {
        Integer did = (Integer) session.getAttribute("driver_id");
        model.addAttribute("pending", rideService.getPendingRides());
        model.addAttribute("current", rideService.getCurrentDriverRide(did));
        Driver d = driverService.findById(did);
        model.addAttribute("available", d.getIsAvailable());
        model.addAttribute("earnings", d.getEarnings());
        return "driver_dashboard";
    }

    @PostMapping("/driver_dashboard")
    public String dashboardPost(@RequestParam(required=false) String toggle,
                                @RequestParam(required=false) Integer assign,
                                @RequestParam(required=false) Integer complete,
                                HttpSession session, RedirectAttributes redirectAttributes) {
        Integer did = (Integer) session.getAttribute("driver_id");
        if (toggle != null) {
            driverService.toggleAvailability(did);
            redirectAttributes.addFlashAttribute("info", "Availability toggled.");
        }
        if (assign != null) {
            if (rideService.getCurrentDriverRide(did) != null) {
                redirectAttributes.addFlashAttribute("warning", "Finish current ride.");
            } else {
                if(rideService.driverAssignRide(assign, did)) {
                    redirectAttributes.addFlashAttribute("success", "Ride assigned.");
                } else {
                    redirectAttributes.addFlashAttribute("danger", "Ride no longer available.");
                }
            }
        }
        if (complete != null) {
            if(rideService.driverCompleteRide(complete, did)) {
                redirectAttributes.addFlashAttribute("success", "Ride completed.");
            }
        }
        return "redirect:/driver_dashboard";
    }

    @GetMapping("/driver_history")
    public String history(HttpSession session, Model model) {
        Integer did = (Integer) session.getAttribute("driver_id");
        model.addAttribute("history", rideService.getDriverHistory(did));
        Driver d = driverService.findById(did);
        model.addAttribute("total", d.getEarnings());
        return "driver_history";
    }
}
