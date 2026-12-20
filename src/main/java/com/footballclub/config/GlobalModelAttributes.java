package com.footballclub.config;

import com.footballclub.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Values that every Thymeleaf page needs (active menu item, pending-requests badge). */
@ControllerAdvice(basePackages = "com.footballclub.controller")
public class GlobalModelAttributes {

    private final RegistrationService registrationService;

    public GlobalModelAttributes(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("pendingRegistrations")
    public long pendingRegistrations(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/admin") ? registrationService.countPending() : 0;
    }
}
