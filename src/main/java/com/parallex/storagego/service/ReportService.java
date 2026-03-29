package com.parallex.storagego.service;

import com.parallex.storagego.entity.enums.MovementTypeEnum;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;

/**
 * Interfaz del servicio de Reportes
 * Maneja la generación de reportes en formato PDF
 */
public interface ReportService {

    /**
     * Genera un reporte PDF de todos los movimientos
     */
    ByteArrayOutputStream generateMovementsReport(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Genera un reporte PDF de movimientos de un producto específico
     */
    ByteArrayOutputStream generateProductMovementsReport(Long productId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Genera un reporte PDF de inventario actual
     */
    ByteArrayOutputStream generateInventoryReport();

    /**
     * Genera un reporte PDF de productos con stock bajo
     */
    ByteArrayOutputStream generateLowStockReport();

    /**
     * Genera un reporte PDF de usuarios registrados
     */
    ByteArrayOutputStream generateUsersReport();

    /**
     * Genera un reporte PDF de movimientos por tipo
     */
    ByteArrayOutputStream generateMovementsByTypeReport(MovementTypeEnum tipoMovimiento, 
                                                        LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Genera un reporte PDF de actividad de usuario
     */
    ByteArrayOutputStream generateUserActivityReport(Long userId);

    /**
     * Obtiene el nombre de archivo sugerido para un reporte
     */
    String getReportFileName(String reportType);
}

