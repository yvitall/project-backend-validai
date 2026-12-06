package com.yvital.validai.api.mapper;

import org.springframework.stereotype.Component;
import com.yvital.validai.api.dto.response.CertificateResponseDTO;
import com.yvital.validai.domain.model.Certificate;

@Component
public class CertificateMapper {

    public CertificateResponseDTO toResponse(Certificate certificate) {
        CertificateResponseDTO dto = new CertificateResponseDTO();
        dto.setId(certificate.getId());
        // Acessa o ID da inscrição sem expor a entidade Registration completa
        dto.setRegistrationId(certificate.getRegistration().getId());
        dto.setIssueDate(certificate.getIssueDate());
        dto.setCertificateCode(certificate.getCertificateCode());
        dto.setPdfUrl(certificate.getPdfUrl());

        dto.setParticipantName(
                certificate.getRegistration().getUser().getFirstName() + " " +
                        certificate.getRegistration().getUser().getLastName());
        dto.setEventTitle(certificate.getRegistration().getEvent().getTitle());
        dto.setWorkload(certificate.getRegistration().getEvent().getWorkload());
        return dto;
    }
}