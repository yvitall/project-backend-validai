package com.yvital.validai.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yvital.validai.domain.enums.StatusRegistrations;
import com.yvital.validai.domain.model.Registration;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByUserIdAndEventId(Long userId, Long eventId); // validar duplicidade RN04

    long countByEventIdAndStatus(Long eventId, StatusRegistrations status); // validar quantidade de pessoas ativas no
                                                                            // evento RN11

    Optional<Registration> findByQrCode(String qrCode); // busca do qrcode do usuário inscrito no evento --> Optional pq
                                                        // retornar notfound significa que o qrcode é inválido/errado

    List<Registration> findByUserId(Long userId); // listar eventos nos quais o usuário está inscrito --> List pq
                                                  // retornar uma lista vazia significa que nao há inscrições

    List<Registration> findByEventId(Long eventId); // listar inscritos em um evento --> List pq retornar uma lista
                                                    // vazia significa que nao há inscrições e não é erro retornar vazio
}
