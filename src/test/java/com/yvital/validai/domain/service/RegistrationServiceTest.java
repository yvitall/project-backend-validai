package com.yvital.validai.domain.service;

import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yvital.validai.domain.enums.StatusEvent;
import com.yvital.validai.domain.enums.StatusRegistrations;
import com.yvital.validai.domain.model.Event;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.repository.EventRepository;
import com.yvital.validai.domain.repository.RegistrationRepository;

@ExtendWith(MockitoExtension.class)
public class RegistrationServiceTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private RegistrationService registrationService;

    private Event eventoMock;
    private User usuarioMock;

    @BeforeEach
    void setUp() {
        eventoMock = new Event();
        eventoMock.setId(1L);
        eventoMock.setStatus(StatusEvent.ACTIVE);
        eventoMock.setCapacity(10);
        eventoMock.setDate(LocalDate.now().plusDays(5)); // Evento no futuro

        usuarioMock = new User();
        usuarioMock.setId(1L);
    }

    @Test // --- CENÁRIO POSITIVO --
    void createRegistration_deveInscreverUsuario_quandoTudoValido() {
        // ARRANGE -- Preparando cenário

        when(eventRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(registrationRepository.existsByUserIdAndEventId(1L, 1L)).thenReturn(false);

        when(registrationRepository.countByEventIdAndStatus(1L, StatusRegistrations.ACTIVE)).thenReturn(5L);
    }
}
