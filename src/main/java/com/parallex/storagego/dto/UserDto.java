package com.parallex.storagego.dto;

import com.parallex.storagego.entity.enums.RoleEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para Usuario
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;

    @NotBlank(message = "El nombre no puede estar vacío")
    private String nombre;

    @NotBlank(message = "El email no puede estar vacío")
    @Email(message = "El email debe ser válido")
    private String email;

    private RoleEnum role;

    private Boolean activo;

    private Boolean baneado;

    private String razonBaneo;

    private String telefonoContacto;

    private String direccion;

    private LocalDateTime fechaCreacion;

    private LocalDateTime ultimaActualizacion;
}

