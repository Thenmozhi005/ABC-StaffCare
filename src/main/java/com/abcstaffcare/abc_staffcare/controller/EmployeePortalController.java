package com.abcstaffcare.abc_staffcare.controller;

import com.abcstaffcare.abc_staffcare.security.EmployeePrincipal;
import com.abcstaffcare.abc_staffcare.service.EmployeePortalService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/employee")
public class EmployeePortalController {

    private final EmployeePortalService employeePortalService;

    public EmployeePortalController(EmployeePortalService employeePortalService) {
        this.employeePortalService = employeePortalService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @AuthenticationPrincipal EmployeePrincipal principal,
            Model model) {
        model.addAttribute("profile", employeePortalService.getProfile(principal.getEmployeeId()));
        model.addAttribute("announcements",
                employeePortalService.getActiveAnnouncements().stream().limit(3).toList());
        model.addAttribute("activePage", "dashboard");
        return "employee/dashboard";
    }

    @GetMapping("/profile")
    public String profile(
            @AuthenticationPrincipal EmployeePrincipal principal,
            Model model) {
        model.addAttribute("profile", employeePortalService.getProfile(principal.getEmployeeId()));
        model.addAttribute("activePage", "profile");
        return "employee/profile";
    }

    @GetMapping("/announcements")
    public String announcements(
            @AuthenticationPrincipal EmployeePrincipal principal,
            Model model) {
        model.addAttribute("profile", employeePortalService.getProfile(principal.getEmployeeId()));
        model.addAttribute("announcements", employeePortalService.getActiveAnnouncements());
        model.addAttribute("activePage", "announcements");
        return "employee/announcements";
    }

    @GetMapping("/assistant")
    public String assistant(
            @AuthenticationPrincipal EmployeePrincipal principal,
            Model model) {
        model.addAttribute("profile", employeePortalService.getProfile(principal.getEmployeeId()));
        model.addAttribute("activePage", "assistant");
        return "employee/assistant";
    }

    @GetMapping("")
    public String employeeHome() {
        return "redirect:/employee/dashboard";
    }
}
