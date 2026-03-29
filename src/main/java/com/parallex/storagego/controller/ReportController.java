package com.parallex.storagego.controller;

import com.parallex.storagego.entity.enums.MovementTypeEnum;
import com.parallex.storagego.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controlador REST para generación de reportes en PDF
 */
@Slf4j
@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Generación de reportes en PDF")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService reportService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Genera un reporte de movimientos
     */
    @GetMapping("/movimientos")
    @Operation(summary = "Generar reporte de movimientos")
    public ResponseEntity<byte[]> generateMovementsReport(
            @RequestParam String startDate, @RequestParam String endDate) {
        log.info("Generando reporte de movimientos entre {} y {}", startDate, endDate);

        LocalDateTime start = LocalDateTime.parse(startDate, DATE_FORMATTER);
        LocalDateTime end = LocalDateTime.parse(endDate, DATE_FORMATTER);

        ByteArrayOutputStream pdf = reportService.generateMovementsReport(start, end);

        return buildPdfResponse(pdf, "movimientos");
    }

    /**
     * Genera un reporte de movimientos de un producto
     */
    @GetMapping("/movimientos/producto/{productId}")
    @Operation(summary = "Generar reporte de movimientos de producto")
    public ResponseEntity<byte[]> generateProductMovementsReport(
            @PathVariable Long productId,
            @RequestParam String startDate, @RequestParam String endDate) {
        log.info("Generando reporte de movimientos del producto {}", productId);

        LocalDateTime start = LocalDateTime.parse(startDate, DATE_FORMATTER);
        LocalDateTime end = LocalDateTime.parse(endDate, DATE_FORMATTER);

        ByteArrayOutputStream pdf = reportService.generateProductMovementsReport(productId, start, end);

        return buildPdfResponse(pdf, "movimientos_producto_" + productId);
    }

    /**
     * Genera un reporte de inventario
     */
    @GetMapping("/inventario")
    @Operation(summary = "Generar reporte de inventario")
    public ResponseEntity<byte[]> generateInventoryReport() {
        log.info("Generando reporte de inventario");

        ByteArrayOutputStream pdf = reportService.generateInventoryReport();

        return buildPdfResponse(pdf, "inventario");
    }

    /**
     * Genera un reporte de productos con stock bajo
     */
    @GetMapping("/stock-bajo")
    @Operation(summary = "Generar reporte de stock bajo")
    public ResponseEntity<byte[]> generateLowStockReport() {
        log.info("Generando reporte de stock bajo");

        ByteArrayOutputStream pdf = reportService.generateLowStockReport();

        return buildPdfResponse(pdf, "stock_bajo");
    }

    /**
     * Genera un reporte de usuarios
     */
    @GetMapping("/usuarios")
    @Operation(summary = "Generar reporte de usuarios")
    public ResponseEntity<byte[]> generateUsersReport() {
        log.info("Generando reporte de usuarios");

        ByteArrayOutputStream pdf = reportService.generateUsersReport();

        return buildPdfResponse(pdf, "usuarios");
    }

    /**
     * Genera un reporte de movimientos por tipo
     */
    @GetMapping("/movimientos/tipo/{tipo}")
    @Operation(summary = "Generar reporte de movimientos por tipo")
    public ResponseEntity<byte[]> generateMovementsByTypeReport(
            @PathVariable String tipo,
            @RequestParam String startDate, @RequestParam String endDate) {
        log.info("Generando reporte de movimientos tipo {}", tipo);

        LocalDateTime start = LocalDateTime.parse(startDate, DATE_FORMATTER);
        LocalDateTime end = LocalDateTime.parse(endDate, DATE_FORMATTER);
        MovementTypeEnum tipoEnum = MovementTypeEnum.valueOf(tipo.toUpperCase());

        ByteArrayOutputStream pdf = reportService.generateMovementsByTypeReport(tipoEnum, start, end);

        return buildPdfResponse(pdf, "movimientos_" + tipo);
    }

    /**
     * Genera un reporte de actividad de usuario
     */
    @GetMapping("/usuario/{userId}")
    @Operation(summary = "Generar reporte de actividad de usuario")
    public ResponseEntity<byte[]> generateUserActivityReport(@PathVariable Long userId) {
        log.info("Generando reporte de actividad del usuario {}", userId);

        ByteArrayOutputStream pdf = reportService.generateUserActivityReport(userId);

        return buildPdfResponse(pdf, "actividad_usuario_" + userId);
    }

    /**
     * Construye una respuesta HTTP con el PDF generado
     */
    private ResponseEntity<byte[]> buildPdfResponse(ByteArrayOutputStream pdf, String reportType) {
        byte[] pdfContent = pdf.toByteArray();

        if (pdfContent.length == 0) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentLength(pdfContent.length);
        headers.setContentDispositionFormData("attachment", reportService.getReportFileName(reportType));

        return new ResponseEntity<>(pdfContent, headers, HttpStatus.OK);
    }
}

