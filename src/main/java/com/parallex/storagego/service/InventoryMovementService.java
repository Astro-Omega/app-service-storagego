package com.parallex.storagego.service;

import com.parallex.storagego.dto.InventoryMovementDto;
import com.parallex.storagego.entity.enums.MovementTypeEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

/**
 * Interfaz del servicio de Movimientos de Inventario
 * Maneja el registro y auditoría de todos los movimientos
 */
public interface InventoryMovementService {

    /**
     * Obtiene un movimiento por su ID
     */
    InventoryMovementDto getMovementById(Long id);

    /**
     * Obtiene todos los movimientos
     */
    Page<InventoryMovementDto> getAllMovements(Pageable pageable);

    /**
     * Obtiene movimientos de un producto específico
     */
    Page<InventoryMovementDto> getMovementsByProduct(Long productId, Pageable pageable);

    /**
     * Obtiene movimientos de un usuario específico
     */
    Page<InventoryMovementDto> getMovementsByUser(Long userId, Pageable pageable);

    /**
     * Obtiene movimientos por tipo
     */
    Page<InventoryMovementDto> getMovementsByType(MovementTypeEnum tipoMovimiento, Pageable pageable);

    /**
     * Obtiene movimientos en un rango de fechas
     */
    Page<InventoryMovementDto> getMovementsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Obtiene movimientos de un producto en un rango de fechas
     */
    Page<InventoryMovementDto> getMovementsByProductAndDateRange(Long productId, LocalDateTime startDate,
                                                                   LocalDateTime endDate, Pageable pageable);

    /**
     * Registra una entrada de producto
     */
    InventoryMovementDto recordEntrada(Long productoId, Long usuarioId, Integer cantidad, String descripcion);

    /**
     * Registra una salida de producto
     */
    InventoryMovementDto recordSalida(Long productoId, Long usuarioId, Integer cantidad, String descripcion);

    /**
     * Registra un ajuste de cantidad
     */
    InventoryMovementDto recordAjuste(Long productoId, Long usuarioId, Integer cantidadAjuste, String descripcion);

    /**
     * Registra una devolución de producto
     */
    InventoryMovementDto recordDevolucion(Long productoId, Long usuarioId, Integer cantidad, String descripcion);

    /**
     * Cuenta el total de movimientos registrados
     */
    long countTotalMovements();

    /**
     * Obtiene el total de movimientos por tipo
     */
    long countMovementsByType(MovementTypeEnum tipoMovimiento);
}

