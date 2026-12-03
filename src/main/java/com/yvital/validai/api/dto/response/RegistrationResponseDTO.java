package com.yvital.validai.api.dto.response;

import java.time.LocalDateTime;
import com.yvital.validai.domain.enums.StatusRegistrations;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationResponseDTO {

    private Long id;
    private Long userId;
    private Long eventId;
    private LocalDateTime registrationAt;
    private StatusRegistrations status;
    private boolean attendanceConfirmed;
    private LocalDateTime attendanceConfirmedAt;
    private String qrCode;
}