package com.yvital.validai.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificateRequestDTO {
    // O único dado necessário para emitir: o ID da inscrição.
    @NotNull(message = "ID da inscrição é obrigatório.")
    private Long registrationId;
}