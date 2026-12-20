package com.footballclub.mapper;

import com.footballclub.dto.RegistrationResponse;
import com.footballclub.entity.RegistrationRequest;

public final class RegistrationMapper {

    private RegistrationMapper() {
    }

    public static RegistrationResponse toResponse(RegistrationRequest r) {
        return new RegistrationResponse(r.getId(), r.getFullName(), r.getAge(), r.getPosition().name(),
                r.getEmail(), r.getPhone(), r.getStatus().name(), r.getCreatedAt(), r.getAdminNote());
    }
}
