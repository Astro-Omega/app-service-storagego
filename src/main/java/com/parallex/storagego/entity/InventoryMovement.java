package com.parallex.storagego.entity;

import com.parallex.storagego.entity.enums.MovementTypeEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad que registra los movimientos de inventario
 */
@Entity
@Table(name = "inventory_movements", indexes = {
        @Index(name = "idx_product_id", columnList = "producto_id"),
        @Index(name = "idx_user_id", columnList = "usuario_id"),
        @Index(name = "idx_fecha_creacion", columnList = "fecha_creacion")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    @NotNull(message = "El producto no puede ser nulo")
    private Product producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull(message = "El usuario no puede ser nulo")
    private User usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @NotNull(message = "El tipo de movimiento no puede ser nulo")
    private MovementTypeEnum tipoMovimiento;

    @Positive(message = "La cantidad debe ser positiva")
    @Column(nullable = false)
    @NotNull(message = "La cantidad no puede ser nula")
    private Integer cantidad;

    @Column(length = 500)
    private String descripcion;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaProcesamiento;

    /**
     * Obtiene la descripción del movimiento en formato legible
     */
    public String getMovementDescription() {
        return String.format("%s: %s - %d unidades de %s",
                tipoMovimiento.getDescription(),
                fechaCreacion,
                cantidad,
                producto.getNombre());
    }
}

