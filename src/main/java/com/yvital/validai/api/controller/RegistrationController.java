package com.yvital.validai.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yvital.validai.api.dto.request.RegistrationRequestDTO;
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

@RestController // Diz que esta classe responde a requisições HTTP
@RequestMapping("/api/v1") // Prefixo base de todas as rotas do controller
@RequiredArgsConstructor // Gera construtor para injeção
@Tag(name = "Inscrições", description = "Gerenciamento de inscrições em eventos")
public class RegistrationController {

    // Injetamos os serviços e o mapper
    private final RegistrationService registrationService;
    private final UserService userService;
    private final RegistrationMapper registrationMapper;

    @Operation(summary = "Realiza inscrição em um evento")
    @PostMapping("/events/{eventId}/registrations")
    // @PathVariable pega o {eventId} da URL. Authentication pega o usuário do Token
    // JWT
    public ResponseEntity<RegistrationResponseDTO> createRegistration(
            @PathVariable Long eventId,
            Authentication authentication) {

        // 1. Pega o e-mail do usuário logado no token
        String emailUsuarioLogado = authentication.getName();

        // 2. Busca a entidade User completa no banco através do email
        User usuario = userService.findByEmail(emailUsuarioLogado);

        // 3. Chama o Service para fazer a mágica (regras de negócio)
        var inscricaoCriada = registrationService.createRegistration(eventId, usuario);

        // 4. Transforma a Entidade no DTO e devolve com status 201 (Created)
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrationMapper.toResponse(inscricaoCriada));
    }

    @Operation(summary = "Cancela uma inscrição própria")
    @PatchMapping("/registrations/{registrationId}/cancel")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable Long registrationId,
            Authentication authentication) {

        // 1. Pega o usuário logado
        User usuario = userService.findByEmail(authentication.getName());

        // 2. Chama o Service para cancelar (ele valida se a inscrição é do usuário)
        registrationService.cancelRegistration(registrationId, usuario);

        // 3. Devolve status 204 (No Content) - operação bem-sucedida, sem corpo de
        // resposta
        return ResponseEntity.noContent().build();
    }

    /**
     * NOVO: Confirma presença via QR Code.
     * Rota: PATCH /events/{eventId}/registrations/confirm-attendance
     */
    @Operation(summary = "Confirma presença via QR Code (ADMIN ou organizador do evento)")
    @PatchMapping("/events/{eventId}/registrations/confirm-attendance")
    public ResponseEntity<RegistrationResponseDTO> confirmAttendance(
            @PathVariable Long eventId,
            @Valid @RequestBody RegistrationRequestDTO dto, // Recebe o QR Code no corpo
            Authentication authentication) { // Pega o usuário logado do token

        // 1. Busca o usuário logado pelo e-mail do token.
        User user = userService.findByEmail(authentication.getName());

        // 2. Chama o Service para validar e confirmar.
        var updated = registrationService.confirmAttendance(eventId, user, dto.getQrCode());

        // 3. Retorna 200 OK com o DTO da inscrição atualizada.
        return ResponseEntity.ok(registrationMapper.toResponse(updated));
    }

    /**
     * NOVO: Lista as inscrições do próprio usuário.
     * Rota: GET /users/me/registrations
     */
    @Operation(summary = "Lista as inscrições do usuário logado")
    @GetMapping("/users/me/registrations")
    public ResponseEntity<List<RegistrationResponseDTO>> findMyRegistrations(Authentication authentication) {
        // 1. Busca o usuário logado.
        User user = userService.findByEmail(authentication.getName());

        // 2. Chama o Service para buscar as inscrições do usuário.
        List<Registration> list = registrationService.findMyRegistrations(user);

        // 3. Converte cada entidade para DTO e retorna 200 OK.
        return ResponseEntity.ok(list.stream().map(registrationMapper::toResponse).toList());
    }

    /**
     * NOVO: Lista os inscritos de um evento (para organizador/admin).
     * Rota: GET /events/{eventId}/registrations
     */
    @Operation(summary = "Lista os inscritos de um evento (ADMIN ou organizador do evento)")
    @GetMapping("/events/{eventId}/registrations")
    public ResponseEntity<List<RegistrationResponseDTO>> findByEvent(
            @PathVariable Long eventId,
            Authentication authentication) {

        // 1. Busca o usuário logado.
        User user = userService.findByEmail(authentication.getName());

        // 2. Chama o Service (que valida a permissão).
        List<Registration> list = registrationService.findRegistrationsOnEvent(eventId, user);

        // 3. Converte e retorna 200 OK.
        return ResponseEntity.ok(list.stream().map(registrationMapper::toResponse).toList());
    }
}
