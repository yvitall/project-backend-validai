package com.yvital.validai.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.yvital.validai.core.exception.BusinessException;
import com.yvital.validai.core.exception.ResourceNotFoundException;
import com.yvital.validai.domain.enums.UserRole;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.repository.UserRepository;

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

    // --- TESTES DE LOGIN ---
    @Test
    void login_credenciaisValidas_retornaUsuario() {
        User user = new User();
        user.setEmail("test@validai.com");
        user.setPasswordHash("hash_salvo");

        when(userRepository.findByEmail("test@validai.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senha123", "hash_salvo")).thenReturn(true);

        User result = userService.login("TEST@validai.com", "senha123");
        assertNotNull(result);
    }

    @Test
    void login_senhaIncorreta_lancaBusinessException() {
        User user = new User();
        user.setEmail("test@validai.com");
        user.setPasswordHash("hash_salvo");

        // Use anyString() para evitar problemas de maiúscula/minúscula
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // O Service DEVE lançar ResourceNotFoundException (400), não
        // ResourceNotFoundException
        // (404)
        assertThrows(ResourceNotFoundException.class, () -> userService.login("test@validai.com", "senha_errada"));
    }

    // --- TESTES DE BUSCA ---
    @Test
    void findById_encontrado_retornaUsuario() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertNotNull(userService.findById(1L));
    }

    @Test
    void findById_naoEncontrado_lancaResourceNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.findById(99L));
    }

    // --- TESTES DE ATUALIZAÇÃO ---
    @Test
    void updateUser_sucesso() {
        User existing = new User();
        existing.setId(1L);
        existing.setEmail("antigo@email.com");
        User updated = new User();
        updated.setEmail("novo@email.com");
        updated.setFirstName("Novo");
        updated.setLastName("Nome");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("novo@email.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = userService.updateUser(1L, updated);
        assertEquals("novo@email.com", result.getEmail());
    }

    @Test
    void updateUser_emailJaEmUso_lancaBusinessException() {
        User existing = new User();
        existing.setId(1L);
        existing.setEmail("antigo@email.com");
        User updated = new User();
        updated.setEmail("emuso@email.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("emuso@email.com")).thenReturn(true);

        assertThrows(BusinessException.class, () -> userService.updateUser(1L, updated));
    }

    // --- TESTE DE DELEÇÃO ---
    @Test
    void deleteUser_sucesso() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);
        verify(userRepository).delete(user);
    }
}