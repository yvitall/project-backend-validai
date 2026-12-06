package com.yvital.validai.api.dto.response;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificateResponseDTO {
    private Long id;
    private Long registrationId; // Expõe apenas o ID, não a entidade inteira
    private LocalDate issueDate;
    private String certificateCode;
    private String pdfUrl;
    private String participantName; // "João Silva"
    private String eventTitle; // "Workshop de Java"
    private Integer workload; // 8
}