package com.parallex.storagego.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para Producto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {

    private Long id;

    @NotBlank(message = "El nombre del producto no puede estar vacío")
    private String nombre;

    private String descripcion;

    @NotNull(message = "El precio no puede ser nulo")
    @PositiveOrZero(message = "El precio debe ser positivo o cero")
    private BigDecimal precio;

    @NotNull(message = "La cantidad no puede ser nula")
    @PositiveOrZero(message = "La cantidad debe ser positiva o cero")
    private Integer cantidad;

    @PositiveOrZero(message = "La cantidad mínima debe ser positiva o cero")
    private Integer cantidadMinima;

    private String sku;

    private Boolean activo;

    @NotNull(message = "La categoría ID no puede ser nula")
    private Long categoriaId;

    private String categoriaNombre;

    private LocalDateTime fechaCreacion;

    private LocalDateTime ultimaActualizacion;

    private Boolean stockBajo;
}

