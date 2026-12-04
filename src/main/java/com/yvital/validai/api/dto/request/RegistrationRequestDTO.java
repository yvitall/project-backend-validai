package com.yvital.validai.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationRequestDTO {

    @NotBlank(message = "O conteúdo do QR Code é obrigatório.")
    private String qrCode;

}
