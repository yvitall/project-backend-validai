package com.yvital.validai.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yvital.validai.domain.enums.StatusRegistrations;
import com.yvital.validai.domain.model.Registration;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByUserIdAndEventId(Long userId, Long eventId); // validar duplicidade RN04

    long countByEventIdAndStatus(Long eventId, StatusRegistrations status); // validar quantidade de pessoas ativas no
                                                                            // evento RN11

}
