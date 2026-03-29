package com.parallex.storagego.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para respuesta de autenticación con JWT token
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {

    private String token;
    private String tokenType;
    private UserDto usuario;
    private String mensaje;

    public AuthResponseDto(String token, String tokenType, UserDto usuario) {
        this.token = token;
        this.tokenType = tokenType;
        this.usuario = usuario;
        this.mensaje = "Autenticación exitosa";
    }
}

