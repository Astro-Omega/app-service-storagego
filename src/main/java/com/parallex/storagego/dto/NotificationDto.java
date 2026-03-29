package com.parallex.storagego.dto;

import com.parallex.storagego.entity.enums.NotificationTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para Notificación
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDto {

    private Long id;

    private Long usuarioId;

    private String mensaje;

    private NotificationTypeEnum tipo;

    private Boolean leida;

    private String detalles;

    private LocalDateTime fechaCreacion;
}

