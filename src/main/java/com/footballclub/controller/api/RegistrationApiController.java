package com.footballclub.controller.api;

import com.footballclub.dto.RegistrationResponse;
import com.footballclub.entity.RegistrationStatus;
import com.footballclub.mapper.RegistrationMapper;
import com.footballclub.service.RegistrationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Registration requests contain personal data, so the whole /api/registrations path is ADMIN only. */
@RestController
@RequestMapping("/api/registrations")
public class RegistrationApiController {

    private final RegistrationService registrationService;

    public RegistrationApiController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public List<RegistrationResponse> list(@RequestParam(required = false) RegistrationStatus status) {
        return registrationService.findByStatus(status).stream().map(RegistrationMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public RegistrationResponse get(@PathVariable Long id) {
        return RegistrationMapper.toResponse(registrationService.findById(id));
    }
}
