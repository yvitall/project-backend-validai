package com.yvital.validai.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yvital.validai.core.exception.BusinessException;
import com.yvital.validai.core.exception.ResourceNotFoundException;
import com.yvital.validai.domain.enums.StatusRegistrations;
import com.yvital.validai.domain.enums.UserRole;
import com.yvital.validai.domain.model.Certificate;
import com.yvital.validai.domain.model.Event;
import com.yvital.validai.domain.model.Registration;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.repository.CertificateRepository;
import com.yvital.validai.domain.repository.RegistrationRepository;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;
    @Mock
    private RegistrationRepository registrationRepository;
    @InjectMocks
    private CertificateService certificateService;

    private User participante;
    private User organizador;
    private Event evento;
    private Registration inscricao;

    @BeforeEach
    void setUp() {
        participante = new User();
        participante.setId(1L);
        participante.setRole(UserRole.PARTICIPANT);

        organizador = new User();
        organizador.setId(2L);
        organizador.setRole(UserRole.ORGANIZER);

        evento = new Event();
        evento.setId(10L);
        evento.setOrganizer(organizador);
        evento.setTitle("Workshop");
        evento.setWorkload(8);

        inscricao = new Registration();
        inscricao.setId(100L);
        inscricao.setUser(participante);
        inscricao.setEvent(evento);
        inscricao.setStatus(StatusRegistrations.ATTENDED);
        inscricao.setAttendanceConfirmed(true);
    }

    @Test
    void issueCertificate_sucesso() {
        when(registrationRepository.findById(100L)).thenReturn(Optional.of(inscricao));
        when(certificateRepository.existsByRegistrationId(100L)).thenReturn(false);
        when(certificateRepository.save(any(Certificate.class))).thenAnswer(i -> i.getArgument(0));

        Certificate cert = certificateService.issueCertificate(100L, participante);

        assertNotNull(cert);
        assertNotNull(cert.getCertificateCode());
        assertEquals(inscricao, cert.getRegistration());
        verify(certificateRepository).save(any(Certificate.class));
    }

    @Test
    void issueCertificate_semPresenca_lancaBusinessException() {
        inscricao.setAttendanceConfirmed(false);
        when(registrationRepository.findById(100L)).thenReturn(Optional.of(inscricao));

        assertThrows(BusinessException.class,
                () -> certificateService.issueCertificate(100L, participante));
    }

    @Test
    void issueCertificate_jaEmitido_lancaBusinessException() {
        when(registrationRepository.findById(100L)).thenReturn(Optional.of(inscricao));
        when(certificateRepository.existsByRegistrationId(100L)).thenReturn(true);

        assertThrows(BusinessException.class,
                () -> certificateService.issueCertificate(100L, participante));
    }

    @Test
    void issueCertificate_usuarioSemPermissao_lancaAccessDenied() {
        when(registrationRepository.findById(100L)).thenReturn(Optional.of(inscricao));

        User intruso = new User();
        intruso.setId(99L);
        intruso.setRole(UserRole.PARTICIPANT);

        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> certificateService.issueCertificate(100L, intruso));
    }

    @Test
    void issueCertificate_inscricaoNaoEncontrada_lancaResourceNotFound() {
        when(registrationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> certificateService.issueCertificate(999L, participante));
    }
}