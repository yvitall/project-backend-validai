package com.yvital.validai.domain.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yvital.validai.core.exception.BusinessException;
import com.yvital.validai.core.exception.ResourceNotFoundException;
import com.yvital.validai.domain.enums.StatusEvent;
import com.yvital.validai.domain.enums.UserRole;
import com.yvital.validai.domain.model.Event;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.repository.EventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;

    @Transactional
    public Event createEvent(Event event, User organizer) {
        if (event.getDate().isBefore(LocalDate.now().plusDays(1))) {
            throw new BusinessException("O evento deve ser cadastrado para, no mínimo, o dia seguinte.");
        }
        if (eventRepository.existsByTitleAndDate(event.getTitle(), event.getDate())) {
            throw new BusinessException("Já existe um evento com este título nesta data.");
        }
        event.setStatus(StatusEvent.ACTIVE);
        event.setOrganizer(organizer);
        return eventRepository.save(event);
    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public List<Event> findByStatus(StatusEvent status) {
        return eventRepository.findByStatus(status);
    }

    public Event findById(Long id) {
        return eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado."));
    }

    @Transactional
    public Event updateEvent(Long id, Event updated) {
        Event existing = findById(id);
        if (existing.getStatus() != StatusEvent.ACTIVE) {
            throw new BusinessException("Evento cancelado ou finalizado não pode ser editado.");
        }
        if (updated.getDate().isBefore(LocalDate.now().plusDays(1))) {
            throw new BusinessException("A nova data deve ser a partir de amanhã.");
        }
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setDate(updated.getDate());
        existing.setHour(updated.getHour());
        existing.setLocation(updated.getLocation());
        existing.setWorkload(updated.getWorkload());
        existing.setCapacity(updated.getCapacity());
        existing.setSpeakerName(updated.getSpeakerName());
        existing.setSpeakerTitle(updated.getSpeakerTitle());
        return eventRepository.save(existing);
    }

    @Transactional
    public void cancelEvent(Long id) {
        Event event = findById(id);
        if (event.getStatus() == StatusEvent.CANCELED) {
            throw new BusinessException("Evento já está cancelado.");
        }
        event.setStatus(StatusEvent.CANCELED);
        eventRepository.save(event);
    }

    public void verificarPropriedade(Event event, User usuarioLogado) {
        // Se for ADMIN, pode tudo. Se for ORGANIZER, só pode se for o dono.
        if (usuarioLogado.getRole() != UserRole.ADMIN && !event.getOrganizer().getId().equals(usuarioLogado.getId())) {
            throw new BusinessException("Apenas o organizador do evento ou um admin pode realizar esta ação.");
        }
    }
}