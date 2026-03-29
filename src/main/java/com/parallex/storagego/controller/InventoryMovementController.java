package com.parallex.storagego.controller;

import com.parallex.storagego.dto.ApiResponse;
import com.parallex.storagego.dto.InventoryMovementDto;
import com.parallex.storagego.entity.enums.MovementTypeEnum;
import com.parallex.storagego.service.InventoryMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controlador REST para movimientos de inventario
 */
@Slf4j
@RestController
@RequestMapping("/api/movimientos")
@Tag(name = "Movimientos de Inventario", description = "Registro y auditoría de movimientos")
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
public class InventoryMovementController {

    private final InventoryMovementService movementService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public InventoryMovementController(InventoryMovementService movementService) {
        this.movementService = movementService;
    }

    /**
     * Obtiene un movimiento por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener movimiento por ID")
    public ResponseEntity<ApiResponse<InventoryMovementDto>> getMovementById(@PathVariable Long id) {
        log.debug("Obteniendo movimiento con ID: {}", id);
        InventoryMovementDto movement = movementService.getMovementById(id);
        return new ResponseEntity<>(ApiResponse.success(movement), HttpStatus.OK);
    }

    /**
     * Obtiene todos los movimientos
     */
    @GetMapping
    @Operation(summary = "Listar todos los movimientos")
    public ResponseEntity<ApiResponse<Page<InventoryMovementDto>>> getAllMovements(Pageable pageable) {
        log.debug("Obteniendo todos los movimientos");
        Page<InventoryMovementDto> movements = movementService.getAllMovements(pageable);
        return new ResponseEntity<>(ApiResponse.success(movements), HttpStatus.OK);
    }

    /**
     * Obtiene movimientos de un producto
     */
    @GetMapping("/producto/{productId}")
    @Operation(summary = "Obtener movimientos de producto")
    public ResponseEntity<ApiResponse<Page<InventoryMovementDto>>> getMovementsByProduct(
            @PathVariable Long productId, Pageable pageable) {
        log.debug("Obteniendo movimientos del producto: {}", productId);
        Page<InventoryMovementDto> movements = movementService.getMovementsByProduct(productId, pageable);
        return new ResponseEntity<>(ApiResponse.success(movements), HttpStatus.OK);
    }

    /**
     * Obtiene movimientos de un usuario
     */
    @GetMapping("/usuario/{userId}")
    @Operation(summary = "Obtener movimientos de usuario")
    public ResponseEntity<ApiResponse<Page<InventoryMovementDto>>> getMovementsByUser(
            @PathVariable Long userId, Pageable pageable) {
        log.debug("Obteniendo movimientos del usuario: {}", userId);
        Page<InventoryMovementDto> movements = movementService.getMovementsByUser(userId, pageable);
        return new ResponseEntity<>(ApiResponse.success(movements), HttpStatus.OK);
    }

    /**
     * Obtiene movimientos por tipo
     */
    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Obtener movimientos por tipo")
    public ResponseEntity<ApiResponse<Page<InventoryMovementDto>>> getMovementsByType(
            @PathVariable String tipo, Pageable pageable) {
        log.debug("Obteniendo movimientos de tipo: {}", tipo);
        MovementTypeEnum tipoEnum = MovementTypeEnum.valueOf(tipo.toUpperCase());
        Page<InventoryMovementDto> movements = movementService.getMovementsByType(tipoEnum, pageable);
        return new ResponseEntity<>(ApiResponse.success(movements), HttpStatus.OK);
    }

    /**
     * Obtiene movimientos en rango de fechas
     */
    @GetMapping("/rango-fechas")
    @Operation(summary = "Obtener movimientos por rango de fechas")
    public ResponseEntity<ApiResponse<Page<InventoryMovementDto>>> getMovementsByDateRange(
            @RequestParam String startDate, @RequestParam String endDate, Pageable pageable) {
        log.debug("Obteniendo movimientos entre {} y {}", startDate, endDate);
        LocalDateTime start = LocalDateTime.parse(startDate, DATE_FORMATTER);
        LocalDateTime end = LocalDateTime.parse(endDate, DATE_FORMATTER);
        Page<InventoryMovementDto> movements = movementService.getMovementsByDateRange(start, end, pageable);
        return new ResponseEntity<>(ApiResponse.success(movements), HttpStatus.OK);
    }

    /**
     * Registra una entrada de producto
     */
    @PostMapping("/entrada")
    @Operation(summary = "Registrar entrada de producto")
    public ResponseEntity<ApiResponse<InventoryMovementDto>> recordEntrada(
            @RequestParam Long productoId, @RequestParam Long usuarioId,
            @RequestParam Integer cantidad, @RequestParam(required = false) String descripcion) {
        log.info("Registrando entrada de {} unidades del producto {}", cantidad, productoId);
        InventoryMovementDto movement = movementService.recordEntrada(productoId, usuarioId, cantidad,
                descripcion != null ? descripcion : "Entrada de stock");
        return new ResponseEntity<>(ApiResponse.success("Entrada registrada", movement), HttpStatus.CREATED);
    }

    /**
     * Registra una salida de producto
     */
    @PostMapping("/salida")
    @Operation(summary = "Registrar salida de producto")
    public ResponseEntity<ApiResponse<InventoryMovementDto>> recordSalida(
            @RequestParam Long productoId, @RequestParam Long usuarioId,
            @RequestParam Integer cantidad, @RequestParam(required = false) String descripcion) {
        log.info("Registrando salida de {} unidades del producto {}", cantidad, productoId);
        InventoryMovementDto movement = movementService.recordSalida(productoId, usuarioId, cantidad,
                descripcion != null ? descripcion : "Salida de stock");
        return new ResponseEntity<>(ApiResponse.success("Salida registrada", movement), HttpStatus.CREATED);
    }

    /**
     * Registra un ajuste de inventario
     */
    @PostMapping("/ajuste")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Registrar ajuste de inventario")
    public ResponseEntity<ApiResponse<InventoryMovementDto>> recordAjuste(
            @RequestParam Long productoId, @RequestParam Long usuarioId,
            @RequestParam Integer cantidadAjuste, @RequestParam(required = false) String descripcion) {
        log.info("Registrando ajuste de {} unidades del producto {}", cantidadAjuste, productoId);
        InventoryMovementDto movement = movementService.recordAjuste(productoId, usuarioId, cantidadAjuste,
                descripcion != null ? descripcion : "Ajuste de inventario");
        return new ResponseEntity<>(ApiResponse.success("Ajuste registrado", movement), HttpStatus.CREATED);
    }

    /**
     * Registra una devolución
     */
    @PostMapping("/devolucion")
    @Operation(summary = "Registrar devolución de producto")
    public ResponseEntity<ApiResponse<InventoryMovementDto>> recordDevolucion(
            @RequestParam Long productoId, @RequestParam Long usuarioId,
            @RequestParam Integer cantidad, @RequestParam(required = false) String descripcion) {
        log.info("Registrando devolución de {} unidades del producto {}", cantidad, productoId);
        InventoryMovementDto movement = movementService.recordDevolucion(productoId, usuarioId, cantidad,
                descripcion != null ? descripcion : "Devolución de producto");
        return new ResponseEntity<>(ApiResponse.success("Devolución registrada", movement), HttpStatus.CREATED);
    }

    /**
     * Obtiene estadísticas de movimientos
     */
    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas de movimientos")
    public ResponseEntity<ApiResponse<java.util.Map<String, Long>>> getMovementStats() {
        log.debug("Obteniendo estadísticas de movimientos");

        java.util.Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("totalMovimientos", movementService.countTotalMovements());
        stats.put("entradas", movementService.countMovementsByType(MovementTypeEnum.ENTRADA));
        stats.put("salidas", movementService.countMovementsByType(MovementTypeEnum.SALIDA));
        stats.put("ajustes", movementService.countMovementsByType(MovementTypeEnum.AJUSTE));
        stats.put("devoluciones", movementService.countMovementsByType(MovementTypeEnum.DEVOLUCIÓN));

        return new ResponseEntity<>(ApiResponse.success(stats), HttpStatus.OK);
    }
}

