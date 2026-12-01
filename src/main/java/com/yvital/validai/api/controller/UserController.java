package com.yvital.validai.api.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yvital.validai.api.dto.request.UserCreateDTO;
import com.yvital.validai.api.dto.request.UserRoleUpdateDTO;
import com.yvital.validai.api.dto.request.UserUpdateDTO;
import com.yvital.validai.api.dto.response.UserResponseDTO;
import com.yvital.validai.api.mapper.UserMapper;
import com.yvital.validai.domain.enums.UserRole;
import com.yvital.validai.domain.model.User;
import com.yvital.validai.domain.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    // 1.1 Cadastro de Usuário
    @Operation(summary = "Endpoint para cadastro de usuários", description = "Libera acesso ao sistema")
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserCreateDTO request) {
        User userEntity = userMapper.toEntity(request);
        User savedUser = userService.createUser(userEntity);
        UserResponseDTO responseDTO = userMapper.toResponse(savedUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    // 1.9 Listagem de Usuários (Admin)
    @Operation(summary = "Lista todos os usuários", description = "Requer perfil ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<List<UserResponseDTO>> getAllUsers(
            @RequestParam(value = "role", required = false) UserRole role) {
        List<User> users = userService.findByRole(role);
        List<UserResponseDTO> responseDTOs = users.stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // 1.10 Atualização de Papel (Admin)
    @Operation(summary = "Permite alteração de cargo do usuário", description = "Requer perfil ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{userId}/role")
    public ResponseEntity<UserResponseDTO> updateUserRole(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UserRoleUpdateDTO roleUpdate) {
        User updatedUser = userService.updateRole(userId, roleUpdate.getRole());
        return ResponseEntity.ok(userMapper.toResponse(updatedUser));
    }

    // 1.11 Remoção de Usuário (Soft Delete ou Hard Delete)
    @Operation(summary = "Permite exclusão de um usuário", description = "Requer perfil ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable("userId") Long userId) {
        userService.deleteUser(userId); // O método no service cuida da lógica de deleção
        return ResponseEntity.noContent().build();
    }

    // 1.12 Alteração dos Dados Pessoais do Próprio Usuário
    @Operation(summary = "Permite alteração de dados pessoais do próprio usuário", description = "Requer auth")
    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateMyProfile(@Valid @RequestBody UserUpdateDTO updateDTO,
            Authentication authentication) {
        // Pega o e-mail do Token JWT, busca no banco e atualiza APENAS os dados desse
        // usuário.
        User currentUser = userService.findByEmail(authentication.getName());
        User updatedUser = userService.updateUser(currentUser.getId(), userMapper.toEntity(updateDTO));
        return ResponseEntity.ok(userMapper.toResponse(updatedUser));
    }

    @Operation(summary = "Retorna dados do usuário autenticado", description = "Requer auth")
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getMyProfile(Authentication authentication) {
        String email = authentication.getName();

        User user = userService.findByEmail(email);
        return ResponseEntity.ok(userMapper.toResponse(user));
    }
}