package com.parallex.storagego.dto;

import com.parallex.storagego.entity.enums.MovementTypeEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para Movimiento de Inventario
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryMovementDto {

    private Long id;

    @NotNull(message = "El ID del producto no puede ser nulo")
    private Long productoId;

    private String productoNombre;

    private Long usuarioId;

    private String usuarioNombre;

    @NotNull(message = "El tipo de movimiento no puede ser nulo")
    private MovementTypeEnum tipoMovimiento;

    @Positive(message = "La cantidad debe ser positiva")
    @NotNull(message = "La cantidad no puede ser nula")
    private Integer cantidad;

    private String descripcion;

    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaProcesamiento;
}

