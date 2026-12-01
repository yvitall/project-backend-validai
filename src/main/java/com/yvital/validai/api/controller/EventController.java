package com.yvital.validai.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yvital.validai.api.dto.request.EventCreateDTO;
import com.yvital.validai.api.dto.response.EventResponseDTO;
import com.yvital.validai.api.mapper.EventMapper;
import com.yvital.validai.domain.enums.StatusEvent;
import com.yvital.validai.domain.model.Event;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.service.EventService;
import com.yvital.validai.domain.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Tag(name = "Eventos")
public class EventController {
    private final EventService eventService;
    private final UserService userService;
    private final EventMapper eventMapper;

    @Operation(summary = "Cria um novo evento", description = "Requer perfil ADMIN ou ORGANIZER. Regras: data mínima para amanhã (RN08) e título único na data (RN07).")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public ResponseEntity<EventResponseDTO> create(@Valid @RequestBody EventCreateDTO dto, Authentication auth) {
        Event saved = eventService.createEvent(eventMapper.toEntity(dto), userService.findByEmail(auth.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(eventMapper.toResponse(saved));
    }

    @Operation(summary = "Busca todos os eventos", description = "Permite filtrar eventos por status")
    @GetMapping
    public ResponseEntity<List<EventResponseDTO>> findAll(@RequestParam(required = false) StatusEvent status) {
        List<Event> events = (status != null) ? eventService.findByStatus(status) : eventService.findAll();
        return ResponseEntity.ok(events.stream().map(eventMapper::toResponse).toList());
    }

    @Operation(summary = "Deleta um evento", description = "Requer perfil ADMIN ou ORGANIZER.")
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public ResponseEntity<EventResponseDTO> cancel(@PathVariable Long id, Authentication auth) {
        Event event = eventService.findById(id);
        User user = userService.findByEmail(auth.getName());
        eventService.verificarPropriedade(event, user);

        eventService.cancelEvent(id);
        return ResponseEntity.ok(eventMapper.toResponse(event));
    }
}