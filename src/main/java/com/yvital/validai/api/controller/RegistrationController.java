package com.yvital.validai.api.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.yvital.validai.api.dto.request.AttendanceRequestDTO;
import com.yvital.validai.api.dto.response.RegistrationResponseDTO;
import com.yvital.validai.api.mapper.RegistrationMapper;
import com.yvital.validai.domain.model.Registration;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.service.RegistrationService;
import com.yvital.validai.domain.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Inscrições", description = "Gerenciamento de inscrições em eventos")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final UserService userService;
    private final RegistrationMapper registrationMapper;

    // ---------- CRIAÇÃO (qualquer autenticado) ----------
    @Operation(summary = "Realiza inscrição em um evento")
    @PostMapping("/events/{eventId}/registrations")
    public ResponseEntity<RegistrationResponseDTO> createRegistration(
            @PathVariable Long eventId,
            Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        Registration created = registrationService.createRegistration(eventId, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrationMapper.toResponse(created));
    }

    // ---------- CANCELAMENTO (qualquer autenticado, mas só o dono) ----------
    @Operation(summary = "Cancela uma inscrição própria")
    @PatchMapping("/registrations/{registrationId}/cancel")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable Long registrationId,
            Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        registrationService.cancelRegistration(registrationId, user);
        return ResponseEntity.noContent().build();
    }

    // ---------- CONFIRMAÇÃO DE PRESENÇA (ADMIN ou ORGANIZER) ----------
    @Operation(summary = "Confirma presença via QR Code (ADMIN ou organizador do evento)")
    @PatchMapping("/events/{eventId}/registrations/confirm-attendance")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')") // Bloqueia PARTICIPANT na porta
    public ResponseEntity<RegistrationResponseDTO> confirmAttendance(
            @PathVariable Long eventId,
            @Valid @RequestBody AttendanceRequestDTO dto, // Corpo: { "qrCode": "..." }
            Authentication authentication) {

        User user = userService.findByEmail(authentication.getName());

        // ORDEM CORRETA: (eventId, user, qrCode) — conforme a assinatura do Service
        Registration updated = registrationService.confirmAttendance(
                eventId, user, dto.getQrCode());

        return ResponseEntity.ok(registrationMapper.toResponse(updated));
    }

    // ---------- MINHAS INSCRIÇÕES (qualquer autenticado) ----------
    @Operation(summary = "Lista as inscrições do usuário logado")
    @GetMapping("/users/me/registrations")
    public ResponseEntity<List<RegistrationResponseDTO>> findMyRegistrations(
            Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        List<Registration> list = registrationService.findMyRegistrations(user);
        return ResponseEntity.ok(
                list.stream().map(registrationMapper::toResponse).toList());
    }

    // ---------- INSCRITOS DE UM EVENTO (ADMIN ou ORGANIZER) ----------
    @Operation(summary = "Lista os inscritos de um evento (ADMIN ou organizador do evento)")
    @GetMapping("/events/{eventId}/registrations")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')") // Bloqueia PARTICIPANT na porta
    public ResponseEntity<List<RegistrationResponseDTO>> findByEvent(
            @PathVariable Long eventId,
            Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        List<Registration> list = registrationService.findRegistrationsOnEvent(eventId, user);
        return ResponseEntity.ok(
                list.stream().map(registrationMapper::toResponse).toList());
    }
}