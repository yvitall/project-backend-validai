package com.yvital.validai.domain.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;

    // @Transactional garante que se der erro no meio do processo, nada é salvo no
    // banco (Rollback)
    @Transactional
    public Registration createRegistration(Long eventId, User user) {

        // 1. Busca o evento no banco. Se não achar, lança o erro 404
        // (ResourceNotFoundException)
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado."));

        // 2. RN09: Valida se o evento está ATIVO. Se estiver CANCELED ou FINISHED,
        // bloqueia
        if (event.getStatus() != StatusEvent.ACTIVE) {
            throw new BusinessException("Evento não está ativo para inscrições.");
        }

        // 3. RN04: Verifica duplicidade (se o usuário já está inscrito neste evento)
        if (registrationRepository.existsByUserIdAndEventId(user.getId(), eventId)) {
            throw new BusinessException("Você já está inscrito neste evento.");
        }

        // 4. RN11: Conta quantos inscritos ATIVOS existem no evento
        long inscritos = registrationRepository.countByEventIdAndStatus(eventId, StatusRegistrations.ACTIVE);

        // Se a quantidade de inscritos for maior ou igual à capacidade, bloqueia
        if (inscritos >= event.getCapacity()) {
            throw new BusinessException("Evento lotado.");
        }

        // 5. Se passou por todas as validações, cria a nova inscrição
        Registration reg = new Registration();

        // Seta as informações básicas
        reg.setUser(user);
        reg.setEvent(event);
        reg.setRegistrationAt(LocalDateTime.now()); // Data e hora atual
        reg.setStatus(StatusRegistrations.ACTIVE); // Status inicial
        reg.setAttendanceConfirmed(false); // Presença começa como não confirmada

        // RN08 (RNF07): Gera o QR Code único, aleatório (UUID), não sequencial
        reg.setQrCode(UUID.randomUUID().toString());

        // 6. Salva a inscrição no banco e retorna ela (agora com o ID gerado pelo
        // banco)
        return registrationRepository.save(reg);
    }

    @Transactional
    public void cancelRegistration(Long registrationId, User user) {

        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Inscrição não encontrada"));

        if (!registration.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Você só pode cancelar a sua própria inscrição.");
        }

        if (registration.getStatus() != StatusRegistrations.ACTIVE) {
            throw new BusinessException("Apenas inscrições ativas podem ser canceladas.");
        }

        registration.setStatus(StatusRegistrations.CANCELED);
        registrationRepository.save(registration);
    }

    @Transactional
    public Registration confirmAttendance(Long eventId, User user, String qrCode) {
        Registration registration = registrationRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new ResourceNotFoundException("QR Code inválido ou inscrição não encontrada"));

        if (!registration.getEvent().getId().equals(eventId)) {
            throw new BusinessException("QR Code não pertence a este evento");
        }

        if (registration.getStatus() != StatusRegistrations.ACTIVE) {
            throw new BusinessException("Apenas inscrições ativas podem ter presença confirmada.");
        }

        if (registration.getEvent().getDate().isAfter(LocalDate.now())) {
            throw new BusinessException("O evento ainda não ocorreu. Não é possível validar presença.");
        }

        boolean isAdmin = user.getRole() == UserRole.ADMIN;
        boolean isOwner = registration.getEvent().getOrganizer().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new BusinessException("Apenas o organizador do evento ou um ADMIN podem confirmar presença.");
        }

        registration.setStatus(StatusRegistrations.ATTENDED); // Muda para ATTENDED
        registration.setAttendanceConfirmed(true); // Marca como confirmada
        registration.setAttendanceConfirmedAt(LocalDateTime.now()); // Registra o momento exato

        return registrationRepository.save(registration);
    }

    public List<Registration> findMyRegistrations(User user) {
        return registrationRepository.findByUserId(user.getId());
    }

    public List<Registration> findRegistrationsOnEvent(Long eventId, User user) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Não foi encontrado nenhuma inscrição neste evento."));

        boolean isAdmin = user.getRole() == UserRole.ADMIN;
        boolean isOwner = event.getOrganizer().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new BusinessException("Apenas o organizador do evento ou um ADMIN podem ver os inscritos.");
        }

        return registrationRepository.findByEventId(eventId);
    }
}