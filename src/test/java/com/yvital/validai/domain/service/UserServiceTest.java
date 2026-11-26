package com.yvital.validai.domain.service;

import com.yvital.validai.domain.enums.UserRole;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService; // Camada de SERVICE recebendo os dados mockados

    @Test
    void createUser_emailValido_happyPath() {
        // ARRANGE (preparação -- definição dos dados ficticios)
        User userFicticio = new User();
        userFicticio.setEmail("TEST@validai.com");
        userFicticio.setPasswordHash("test@validAI2026");

        when(userRepository.existsByEmail("test@validai.com")).thenReturn(false);
        when(passwordEncoder.encode("test@validAI2026")).thenReturn("test$hash");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // ACT (ação -- o que vai deve ser feito nesse cenário)
        User usuarioSalvo = userService.createUser(userFicticio);

        // ASSERT (validações)
        assertNotNull(usuarioSalvo);
        assertEquals("test@validai.com", usuarioSalvo.getEmail()); // Verifica se limpou o e-mail para minúsculo
        assertEquals("test$hash", usuarioSalvo.getPasswordHash()); // Verifica se salvou a senha criptografada
        assertEquals(UserRole.PARTICIPANT, usuarioSalvo.getRole());

        // VERIFY
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_emailExistente_sadPath() {
        User userFicticio = new User();
        userFicticio.setEmail("test@validai.com");

        // #1 CONSULTA: "banco" deve retornar que existe email
        when(userRepository.existsByEmail("test@validai.com")).thenReturn(true);

        // 2. AÇÃO E VERIFICAÇÃO (Act & Assert)
        // Tentamos cadastrar e esperamos que uma RuntimeException estoure
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.createUser(userFicticio);
        });

        // Verificamos se a mensagem está correta
        assertEquals("Este e-mail já está cadastrado.", exception.getMessage());

        // 3. AUDITORIA (Verify)
        // Garantimos que ele NUNCA tentou salvar no banco
        verify(userRepository, never()).save(any(User.class));
        // Garantimos que ele NUNCA tentou criptografar a senha (porque barrou antes)
        verify(passwordEncoder, never()).encode(anyString());
    }
}