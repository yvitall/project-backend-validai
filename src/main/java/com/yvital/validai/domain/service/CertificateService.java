package com.yvital.validai.domain.service;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yvital.validai.core.exception.BusinessException;
import com.yvital.validai.core.exception.ResourceNotFoundException;
import com.yvital.validai.domain.enums.UserRole;
import com.yvital.validai.domain.model.Certificate;
import com.yvital.validai.domain.model.Registration;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.repository.CertificateRepository;
import com.yvital.validai.domain.repository.RegistrationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final RegistrationRepository registrationRepository;

    /**
     * Emite certificado para uma inscrição.
     * Regras:
     * - RN05: só emite se presença confirmada (attendanceConfirmed = true).
     * - Emissão única: 409 se já existir certificado para a inscrição.
     * - Permissão: titular, organizador do evento ou ADMIN.
     * - RN12: data de emissão = data atual.
     * - RNF07: código único e não sequencial.
     */
    @Transactional
    public Certificate issueCertificate(Long registrationId, User user) {

        // 1. Busca a inscrição. Se não existir → 404.
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inscrição não encontrada com ID: " + registrationId));

        // 2. RN05: presença precisa estar confirmada.
        if (!registration.isAttendanceConfirmed()) {
            throw new BusinessException(
                    "Não é possível emitir certificado sem presença confirmada.");
        }

        // 3. Emissão única por inscrição.
        if (certificateRepository.existsByRegistrationId(registrationId)) {
            throw new BusinessException(
                    "Já existe um certificado emitido para esta inscrição.");
        }

        // 4. Permissão: titular, organizador do evento ou ADMIN.
        boolean isAdmin = user.getRole() == UserRole.ADMIN;
        boolean isTitular = registration.getUser().getId().equals(user.getId());
        boolean isOrganizer = registration.getEvent().getOrganizer().getId().equals(user.getId());

        if (!isAdmin && !isTitular && !isOrganizer) {
            throw new AccessDeniedException(
                    "Apenas o titular, o organizador do evento ou um ADMIN podem emitir o certificado.");
        }

        // 5. Gera o código único (não sequencial).
        String code = "CERT-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();

        // 6. Monta a URL de download usando o próprio código (evita depender do ID
        // gerado).
        String pdfUrl = "/api/v1/certificates/download/" + code;

        // 7. Cria e salva o certificado.
        Certificate certificate = new Certificate();
        certificate.setRegistration(registration);
        certificate.setCertificateCode(code);
        certificate.setPdfUrl(pdfUrl);
        certificate.setIssueDate(LocalDate.now()); // RN12

        return certificateRepository.save(certificate);
    }

    /**
     * Recupera um certificado para download.
     * Permissão: titular, organizador do evento ou ADMIN.
     */
    public Certificate getCertificateForDownload(Long certificateId, User user) {

        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Certificado não encontrado com ID: " + certificateId));

        Registration registration = certificate.getRegistration();

        boolean isAdmin = user.getRole() == UserRole.ADMIN;
        boolean isTitular = registration.getUser().getId().equals(user.getId());
        boolean isOrganizer = registration.getEvent().getOrganizer().getId().equals(user.getId());

        if (!isAdmin && !isTitular && !isOrganizer) {
            throw new AccessDeniedException(
                    "Você não tem permissão para baixar este certificado.");
        }

        return certificate;
    }
}