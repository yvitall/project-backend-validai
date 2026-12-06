package com.yvital.validai.domain.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.yvital.validai.domain.model.Certificate;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    // Verifica se já existe certificado para uma inscrição (RN05 + regra de emissão
    // única)
    boolean existsByRegistrationId(Long registrationId);

    // Busca o certificado de uma inscrição (útil para download pelo registrationId)
    Optional<Certificate> findByRegistrationId(Long registrationId);
}