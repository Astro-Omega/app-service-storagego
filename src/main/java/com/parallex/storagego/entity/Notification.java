package com.parallex.storagego.entity;

import com.parallex.storagego.entity.enums.NotificationTypeEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad que representa notificaciones del sistema para usuarios
 */
@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_user_id", columnList = "usuario_id"),
        @Index(name = "idx_leida", columnList = "leida"),
        @Index(name = "idx_fecha_creacion", columnList = "fecha_creacion")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull(message = "El usuario no puede ser nulo")
    private User usuario;

    @NotBlank(message = "El mensaje no puede estar vacío")
    @Column(nullable = false, length = 500)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @NotNull(message = "El tipo de notificación no puede ser nulo")
    private NotificationTypeEnum tipo;

    @Column(nullable = false)
    @Builder.Default
    private Boolean leida = false;

    @Column(length = 500)
    private String detalles;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Marca la notificación como leída
     */
    public void markAsRead() {
        this.leida = true;
    }

    /**
     * Obtiene la descripción completa de la notificación
     */
    public String getFullDescription() {
        return String.format("[%s] %s - %s", tipo.getCode(), mensaje, detalles != null ? detalles : "");
    }
}

