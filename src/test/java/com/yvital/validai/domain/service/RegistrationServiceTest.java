package com.yvital.validai.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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
import com.yvital.validai.domain.enums.StatusRegistrations;
import com.yvital.validai.domain.enums.UserRole;
import com.yvital.validai.domain.model.Event;
import com.yvital.validai.domain.model.Registration;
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
    private User organizadorMock;
    private Registration registrationMock;

    @BeforeEach
    void setUp() {
        eventoMock = new Event();
        eventoMock.setId(1L);
        eventoMock.setStatus(StatusEvent.ACTIVE);
        eventoMock.setCapacity(10);
        eventoMock.setDate(LocalDate.now().plusDays(5));

        usuarioMock = new User();
        usuarioMock.setId(1L);
        usuarioMock.setRole(UserRole.PARTICIPANT); // ← importante para confirmAttendance

        // ADICIONE: inicializa organizador
        organizadorMock = new User();
        organizadorMock.setId(2L);
        organizadorMock.setRole(UserRole.ORGANIZER);

        // CORRIJA: inicializa registrationMock antes de usar
        registrationMock = new Registration();
        registrationMock.setQrCode("qrcodevalidoteste");
    }

    @Test // --- CENÁRIO POSITIVO --
    void createRegistration_deveInscreverUsuario_quandoTudoValido() {
        // ARRANGE -- Preparando cenário

        when(eventRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(registrationRepository.existsByUserIdAndEventId(1L, 1L)).thenReturn(false);

        when(registrationRepository.countByEventIdAndStatus(1L, StatusRegistrations.ACTIVE)).thenReturn(5L);

        when(registrationRepository.save(any(Registration.class))).thenAnswer(i -> i.getArgument(0));

        // ACT -- Executando ação

        Registration inscricao = registrationService.createRegistration(1L, usuarioMock);

        // ASSERT -- Validação do resultado

        assertNotNull(inscricao);
        assertEquals(StatusRegistrations.ACTIVE, inscricao.getStatus());
        assertNotNull(inscricao.getQrCode());

        // VERIFY -- VERIFICAÇÃO SE O MÉTODO FOI CHAMADO COM QUALQUER OBJETO
        // REGISTRATION
        verify(registrationRepository).save(any(Registration.class));
    }

    @Test // === CENÁRIO NEGATIVO ===
    void createRegistration_deveLancarErro_quandoEventoNaoExistir() {
        // Quando o banco procurar o evento ID 99, diga que NÃO EXISTE (Optional vazio)
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        // O teste espera que o Service lance uma ResourceNotFoundException ao tentar se
        // inscrever no evento 99
        assertThrows(ResourceNotFoundException.class, () -> registrationService.createRegistration(99L, usuarioMock));
    }

    @Test // === CENÁRIO NEGATIVO ===
    void createRegistration_deveLancarErro_quandoEventoEstiverCancelado() { // RN09
        // Altera o status do evento fictício para CANCELADO
        eventoMock.setStatus(StatusEvent.CANCELED);

        // Quando o banco buscar o evento 1, devolva ele já com status CANCELADO
        when(eventRepository.findById(1L)).thenReturn(Optional.of(eventoMock));

        // O teste espera que o Service lance BusinessException por tentar inscrever em
        // evento cancelado
        assertThrows(BusinessException.class, () -> registrationService.createRegistration(1L, usuarioMock));
    }

    @Test // === CENÁRIO NEGATIVO ===
    void createRegistration_deveLancarErro_quandoUsuarioJaInscrito() { // RN04
        // Quando o banco buscar o evento 1, devolva o evento válido
        when(eventRepository.findById(1L)).thenReturn(Optional.of(eventoMock));

        // Quando o banco checar duplicidade, diga que SIM (true), ou seja, já existe
        // inscrição
        when(registrationRepository.existsByUserIdAndEventId(1L, 1L)).thenReturn(true);

        // O teste espera BusinessException por duplicidade de inscrição
        assertThrows(BusinessException.class, () -> registrationService.createRegistration(1L, usuarioMock));
    }

    @Test // === CENÁRIO NEGATIVO ===
    void createRegistration_deveLancarErro_quandoEventoEstiverLotado() { // RN11
        // Quando o banco buscar o evento 1, devolva o evento válido
        when(eventRepository.findById(1L)).thenReturn(Optional.of(eventoMock));

        // Diz que o usuário NÃO está inscrito ainda (para passar da regra de
        // duplicidade)
        when(registrationRepository.existsByUserIdAndEventId(1L, 1L)).thenReturn(false);

        // Simula que já tem 10 inscritos ativos no banco (o limite é a capacity = 10 do
        // eventoMock)
        when(registrationRepository.countByEventIdAndStatus(1L, StatusRegistrations.ACTIVE)).thenReturn(10L);

        // O teste espera BusinessException por lotação
        assertThrows(BusinessException.class, () -> registrationService.createRegistration(1L, usuarioMock));
    }

    @Test
    void confirmAttendance_sucesso() {
        // Cenário: evento já ocorreu, inscrição ACTIVE, usuário é organizador.
        Event eventoPassado = new Event();
        eventoPassado.setId(1L);
        eventoPassado.setDate(LocalDate.now().minusDays(1));
        eventoPassado.setOrganizer(organizadorMock);

        Registration reg = new Registration();
        reg.setId(10L);
        reg.setEvent(eventoPassado);
        reg.setStatus(StatusRegistrations.ACTIVE);
        reg.setQrCode("abc");

        when(registrationRepository.findByQrCode("abc")).thenReturn(Optional.of(reg));
        when(registrationRepository.save(any(Registration.class))).thenAnswer(i -> i.getArgument(0));

        Registration updated = registrationService.confirmAttendance(1L, organizadorMock, "abc");

        assertEquals(StatusRegistrations.ATTENDED, updated.getStatus());
        assertTrue(updated.isAttendanceConfirmed());
        assertNotNull(updated.getAttendanceConfirmedAt());
    }

    @Test
    void confirmAttendance_qrInvalido_lancaResourceNotFound() {
        when(registrationRepository.findByQrCode("invalido")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.confirmAttendance(1L, organizadorMock, "invalido"));
    }

    @Test
    void confirmAttendance_eventoFuturo_lancaBusinessException() {
        Event eventoFuturo = new Event();
        eventoFuturo.setId(1L);
        eventoFuturo.setDate(LocalDate.now().plusDays(1));
        eventoFuturo.setOrganizer(organizadorMock);

        Registration reg = new Registration();
        reg.setId(10L);
        reg.setEvent(eventoFuturo);
        reg.setStatus(StatusRegistrations.ACTIVE);
        reg.setQrCode("abc");

        when(registrationRepository.findByQrCode("abc")).thenReturn(Optional.of(reg));

        assertThrows(BusinessException.class,
                () -> registrationService.confirmAttendance(1L, organizadorMock, "abc"));
    }

    @Test
    void confirmAttendance_usuarioSemPermissao_lancaBusinessException() {
        Event eventoPassado = new Event();
        eventoPassado.setId(1L);
        eventoPassado.setDate(LocalDate.now().minusDays(1));
        eventoPassado.setOrganizer(organizadorMock); // Organizador é outro

        Registration reg = new Registration();
        reg.setId(10L);
        reg.setEvent(eventoPassado);
        reg.setStatus(StatusRegistrations.ACTIVE);
        reg.setQrCode("abc");

        User participante = new User();
        participante.setId(3L);
        participante.setRole(UserRole.PARTICIPANT);

        when(registrationRepository.findByQrCode("abc")).thenReturn(Optional.of(reg));

        assertThrows(BusinessException.class,
                () -> registrationService.confirmAttendance(1L, participante, "abc"));
    }
}
