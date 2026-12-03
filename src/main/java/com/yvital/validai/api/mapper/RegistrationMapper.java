package com.yvital.validai.api.mapper;

import org.springframework.stereotype.Component;
import com.yvital.validai.api.dto.response.RegistrationResponseDTO;
import com.yvital.validai.domain.model.Registration;

@Component
public class RegistrationMapper {

    public RegistrationResponseDTO toResponse(Registration registration) {
        RegistrationResponseDTO dto = new RegistrationResponseDTO();

        dto.setId(registration.getId());

        dto.setUserId(registration.getUser().getId());

        dto.setEventId(registration.getEvent().getId());

        dto.setRegistrationAt(registration.getRegistrationAt());
        dto.setStatus(registration.getStatus());
        dto.setAttendanceConfirmed(registration.isAttendanceConfirmed());
        dto.setAttendanceConfirmedAt(registration.getAttendanceConfirmedAt());
        dto.setQrCode(registration.getQrCode());

        return dto;
    }
}