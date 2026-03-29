package com.parallex.storagego.controller;

import com.parallex.storagego.dto.ApiResponse;
import com.parallex.storagego.dto.AuthResponseDto;
import com.parallex.storagego.dto.LoginDto;
import com.parallex.storagego.dto.UserRegistrationDto;
import com.parallex.storagego.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para operaciones de autenticación
 * Maneja login y registro de usuarios
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Operaciones de autenticación y registro")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Endpoint para el registro de nuevos usuarios
     */
    @PostMapping("/registro")
    @Operation(summary = "Registrar nuevo usuario", description = "Crea una nueva cuenta de usuario en el sistema")
    public ResponseEntity<ApiResponse<AuthResponseDto>> register(@Valid @RequestBody UserRegistrationDto registrationDto) {
        log.info("Solicitud de registro de usuario: {}", registrationDto.getEmail());

        AuthResponseDto response = authService.register(registrationDto);
        return new ResponseEntity<>(
                ApiResponse.success("Usuario registrado exitosamente", response),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint para el login de usuarios
     */
    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario", description = "Autentica un usuario con email y contraseña")
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(@Valid @RequestBody LoginDto loginDto) {
        log.info("Solicitud de login para usuario: {}", loginDto.getEmail());

        AuthResponseDto response = authService.login(loginDto);
        return new ResponseEntity<>(
                ApiResponse.success("Autenticación exitosa", response),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint para validar un token JWT
     */
    @GetMapping("/validar-token")
    @Operation(summary = "Validar token JWT", description = "Verifica si un token JWT es válido")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(@RequestParam String token) {
        log.debug("Validando token JWT");

        boolean isValid = authService.validateToken(token);
        return new ResponseEntity<>(
                ApiResponse.success("Validación completada", isValid),
                HttpStatus.OK
        );
    }

    @GetMapping("/validar-authorization-token")
    public ResponseEntity<ApiResponse<Boolean>> validateAuthorizationToken(
            @RequestHeader("Authorization") String authorizationHeader
    ){
        String token = authorizationHeader.replace("Bearer ", "");
        boolean isValid = authService.validateToken(token);
        return new ResponseEntity<>(
                ApiResponse.success("Validación completada", isValid),
                HttpStatus.OK
        );
    }
}

