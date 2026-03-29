package com.parallex.storagego.service;

import com.parallex.storagego.dto.AuthResponseDto;
import com.parallex.storagego.dto.LoginDto;
import com.parallex.storagego.dto.UserRegistrationDto;

/**
 * Interfaz del servicio de Autenticación
 */
public interface AuthService {

    /**
     * Registra un nuevo usuario en el sistema
     */
    AuthResponseDto register(UserRegistrationDto registrationDto);

    /**
     * Autentica a un usuario con sus credenciales
     */
    AuthResponseDto login(LoginDto loginDto);

    /**
     * Valida si un token JWT es válido
     */
    boolean validateToken(String token);
}

