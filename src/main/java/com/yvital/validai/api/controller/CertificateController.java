package com.yvital.validai.api.controller;

import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.yvital.validai.api.dto.request.CertificateRequestDTO;
import com.yvital.validai.api.dto.response.CertificateResponseDTO;
import com.yvital.validai.api.mapper.CertificateMapper;
import com.yvital.validai.domain.model.Certificate;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.service.CertificateService;
import com.yvital.validai.domain.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/certificates")
@RequiredArgsConstructor
@Tag(name = "Certificados", description = "Emissão e download de certificados")
public class CertificateController {

    private final CertificateService certificateService;
    private final UserService userService;
    private final CertificateMapper certificateMapper;

    @Operation(summary = "Emite um certificado para uma inscrição com presença confirmada")
    @PostMapping
    public ResponseEntity<CertificateResponseDTO> issue(
            @Valid @RequestBody CertificateRequestDTO dto,
            Authentication authentication) {

        User user = userService.findByEmail(authentication.getName());
        Certificate certificate = certificateService.issueCertificate(
                dto.getRegistrationId(), user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(certificateMapper.toResponse(certificate));
    }

    @Operation(summary = "Baixa o certificado em formato de texto (MVP)")
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(
            @PathVariable Long id,
            Authentication authentication) {

        User user = userService.findByEmail(authentication.getName());
        Certificate certificate = certificateService.getCertificateForDownload(id, user);

        // MVP: gera um texto simples com os dados do certificado.
        // Em produção, substituir por geração real de PDF (iText/OpenPDF).
        String content = String.format(
                "CERTIFICADO VALIDAI%n%n" +
                        "Código: %s%n" +
                        "Emitido em: %s%n" +
                        "Participante: %s %s%n" +
                        "Evento: %s%n" +
                        "Carga horária: %d horas%n",
                certificate.getCertificateCode(),
                certificate.getIssueDate(),
                certificate.getRegistration().getUser().getFirstName(),
                certificate.getRegistration().getUser().getLastName(),
                certificate.getRegistration().getEvent().getTitle(),
                certificate.getRegistration().getEvent().getWorkload());

        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDispositionFormData(
                "attachment", "certificado-" + certificate.getCertificateCode() + ".txt");

        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }
}