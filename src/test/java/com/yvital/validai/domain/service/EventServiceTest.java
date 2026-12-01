package com.yvital.validai.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yvital.validai.core.exception.BusinessException;
import com.yvital.validai.core.exception.ResourceNotFoundException;
import com.yvital.validai.domain.enums.StatusEvent;
import com.yvital.validai.domain.model.Event;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.repository.EventRepository;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {
    @Mock
    private EventRepository repo;
    @InjectMocks
    private EventService service;
    private Event event;
    private User org;

    @BeforeEach
    void setUp() {
        org = new User();
        org.setId(1L);
        event = new Event();
        event.setTitle("Workshop");
        event.setDate(LocalDate.now().plusDays(5));
        event.setCapacity(50);
        event.setWorkload(4);
    }

    @Test
    void create_sucesso() {
        when(repo.existsByTitleAndDate(any(), any())).thenReturn(false);
        when(repo.save(any())).thenReturn(event);
        assertEquals(StatusEvent.ACTIVE, service.createEvent(event, org).getStatus());
    }

    @Test
    void create_dataInvalida() {
        event.setDate(LocalDate.now());
        assertThrows(BusinessException.class, () -> service.createEvent(event, org));
    }

    @Test
    void create_duplicado() {
        when(repo.existsByTitleAndDate(any(), any())).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.createEvent(event, org));
    }

    @Test
    void findById_sucesso() {
        when(repo.findById(1L)).thenReturn(Optional.of(event));
        assertNotNull(service.findById(1L));
    }

    @Test
    void findById_404() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void cancel_sucesso() {
        when(repo.findById(1L)).thenReturn(Optional.of(event));
        service.cancelEvent(1L);
        assertEquals(StatusEvent.CANCELED, event.getStatus());
    }

    @Test
    void cancel_jaCancelado() {
        event.setStatus(StatusEvent.CANCELED);
        when(repo.findById(1L)).thenReturn(Optional.of(event));
        assertThrows(BusinessException.class, () -> service.cancelEvent(1L));
    }

    @Test
    void update_sucesso() {
        Event up = new Event();
        up.setTitle("Novo");
        up.setDate(LocalDate.now().plusDays(10));
        up.setCapacity(10);
        up.setWorkload(2);
        event.setStatus(StatusEvent.ACTIVE);
        when(repo.findById(1L)).thenReturn(Optional.of(event));
        when(repo.save(any(Event.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals("Novo", service.updateEvent(1L, up).getTitle());
    }

    @Test
    void update_cancelado() {
        event.setStatus(StatusEvent.CANCELED);
        when(repo.findById(1L)).thenReturn(Optional.of(event));
        assertThrows(BusinessException.class, () -> service.updateEvent(1L, new Event()));
    }

    @Test
    void update_dataPassado() {
        Event up = new Event();
        up.setDate(LocalDate.now().minusDays(1));
        event.setStatus(StatusEvent.ACTIVE);
        when(repo.findById(1L)).thenReturn(Optional.of(event));
        assertThrows(BusinessException.class, () -> service.updateEvent(1L, up));
    }

    @Test
    void findAll_retornaLista() {
        when(repo.findAll()).thenReturn(java.util.List.of(event));
        assertEquals(1, service.findAll().size());
    }
}