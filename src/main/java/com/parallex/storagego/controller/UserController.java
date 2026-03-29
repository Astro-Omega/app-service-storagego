package com.parallex.storagego.controller;

import com.parallex.storagego.dto.ApiResponse;
import com.parallex.storagego.dto.UserDto;
import com.parallex.storagego.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para gestión de usuarios
 * Solo accessible para administradores
 */
@Slf4j
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios (solo admin)")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Obtiene un usuario por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        log.debug("Obteniendo usuario con ID: {}", id);
        UserDto user = userService.getUserById(id);
        return new ResponseEntity<>(ApiResponse.success(user), HttpStatus.OK);
    }

    /**
     * Obtiene todos los usuarios con paginación
     */
    @GetMapping
    @Operation(summary = "Listar todos los usuarios")
    public ResponseEntity<ApiResponse<Page<UserDto>>> getAllUsers(Pageable pageable) {
        log.debug("Obteniendo todos los usuarios");
        Page<UserDto> users = userService.getAllUsers(pageable);
        return new ResponseEntity<>(ApiResponse.success(users), HttpStatus.OK);
    }

    /**
     * Busca usuarios por término
     */
    @GetMapping("/buscar")
    @Operation(summary = "Buscar usuarios")
    public ResponseEntity<ApiResponse<Page<UserDto>>> searchUsers(
            @RequestParam String searchTerm, Pageable pageable) {
        log.debug("Buscando usuarios con término: {}", searchTerm);
        Page<UserDto> users = userService.searchUsers(searchTerm, pageable);
        return new ResponseEntity<>(ApiResponse.success(users), HttpStatus.OK);
    }

    /**
     * Obtiene usuarios baneados
     */
    @GetMapping("/baneados")
    @Operation(summary = "Listar usuarios baneados")
    public ResponseEntity<ApiResponse<Page<UserDto>>> getBannedUsers(Pageable pageable) {
        log.debug("Obteniendo usuarios baneados");
        Page<UserDto> users = userService.getBannedUsers(pageable);
        return new ResponseEntity<>(ApiResponse.success(users), HttpStatus.OK);
    }

    /**
     * Actualiza un usuario
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable Long id, @Valid @RequestBody UserDto userDto) {
        log.info("Actualizando usuario con ID: {}", id);
        UserDto updatedUser = userService.updateUser(id, userDto);
        return new ResponseEntity<>(ApiResponse.success("Usuario actualizado", updatedUser), HttpStatus.OK);
    }

    /**
     * Banea a un usuario
     */
    @PostMapping("/{id}/banear")
    @Operation(summary = "Banear usuario")
    public ResponseEntity<ApiResponse<UserDto>> banUser(
            @PathVariable Long id, @RequestParam String razonBaneo) {
        log.warn("Baneando usuario con ID: {}", id);
        UserDto bannedUser = userService.banUser(id, razonBaneo);
        return new ResponseEntity<>(ApiResponse.success("Usuario baneado", bannedUser), HttpStatus.OK);
    }

    /**
     * Desbanea a un usuario
     */
    @PostMapping("/{id}/desbanear")
    @Operation(summary = "Desbanear usuario")
    public ResponseEntity<ApiResponse<UserDto>> unbanUser(@PathVariable Long id) {
        log.info("Desbaneando usuario con ID: {}", id);
        UserDto unbannedUser = userService.unbanUser(id);
        return new ResponseEntity<>(ApiResponse.success("Usuario desbaneado", unbannedUser), HttpStatus.OK);
    }

    /**
     * Desactiva un usuario
     */
    @PostMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar usuario")
    public ResponseEntity<ApiResponse<UserDto>> deactivateUser(@PathVariable Long id) {
        log.info("Desactivando usuario con ID: {}", id);
        UserDto deactivatedUser = userService.deactivateUser(id);
        return new ResponseEntity<>(ApiResponse.success("Usuario desactivado", deactivatedUser), HttpStatus.OK);
    }

    /**
     * Activa un usuario
     */
    @PostMapping("/{id}/activar")
    @Operation(summary = "Activar usuario")
    public ResponseEntity<ApiResponse<UserDto>> activateUser(@PathVariable Long id) {
        log.info("Activando usuario con ID: {}", id);
        UserDto activatedUser = userService.activateUser(id);
        return new ResponseEntity<>(ApiResponse.success("Usuario activado", activatedUser), HttpStatus.OK);
    }

    /**
     * Obtiene estadísticas de usuarios
     */
    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas de usuarios")
    public ResponseEntity<ApiResponse<java.util.Map<String, Long>>> getUserStats() {
        log.debug("Obteniendo estadísticas de usuarios");

        java.util.Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("usuariosActivos", userService.countActiveUsers());
        stats.put("usuariosBaneados", userService.countBannedUsers());

        return new ResponseEntity<>(ApiResponse.success(stats), HttpStatus.OK);
    }
}

