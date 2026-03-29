package com.parallex.storagego.service.impl;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.parallex.storagego.entity.InventoryMovement;
import com.parallex.storagego.entity.Product;
import com.parallex.storagego.entity.User;
import com.parallex.storagego.entity.enums.MovementTypeEnum;
import com.parallex.storagego.repository.InventoryMovementRepository;
import com.parallex.storagego.repository.ProductRepository;
import com.parallex.storagego.repository.UserRepository;
import com.parallex.storagego.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Implementación del servicio de Reportes
 * Genera reportes en formato PDF usando iText
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final InventoryMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ReportServiceImpl(InventoryMovementRepository movementRepository, ProductRepository productRepository,
                            UserRepository userRepository) {
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ByteArrayOutputStream generateMovementsReport(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generando reporte de movimientos entre {} y {}", startDate, endDate);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Agregar título
            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("REPORTE DE MOVIMIENTOS DE INVENTARIO")
                    .setFont(titleFont)
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            // Agregar información del reporte
            Paragraph info = new Paragraph(
                    "Período: " + startDate.format(DATE_FORMATTER) + " - " + endDate.format(DATE_FORMATTER))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(10);
            document.add(info);

            document.add(new Paragraph("\n"));

            // Obtener movimientos
            Page<InventoryMovement> movements = movementRepository.findByDateRange(startDate, endDate, Pageable.unpaged());
            List<InventoryMovement> movementList = movements.getContent();

            if (movementList.isEmpty()) {
                document.add(new Paragraph("No hay movimientos en el período especificado."));
                document.close();
                return outputStream;
            }

            // Crear tabla
            Table table = new Table(UnitValue.createPercentArray(new float[]{10, 20, 15, 15, 15, 15, 10}));
            table.setWidth(UnitValue.createPercentValue(100));

            // Agregar encabezados
            addHeaderCell(table, "ID");
            addHeaderCell(table, "Producto");
            addHeaderCell(table, "Usuario");
            addHeaderCell(table, "Tipo");
            addHeaderCell(table, "Cantidad");
            addHeaderCell(table, "Fecha");
            addHeaderCell(table, "Descripción");

            // Agregar datos
            for (InventoryMovement movement : movementList) {
                table.addCell(movement.getId().toString());
                table.addCell(movement.getProducto().getNombre());
                table.addCell(movement.getUsuario().getNombre());
                table.addCell(movement.getTipoMovimiento().getCode());
                table.addCell(movement.getCantidad().toString());
                table.addCell(movement.getFechaCreacion().format(DATE_FORMATTER));
                table.addCell(movement.getDescripcion() != null ? movement.getDescripcion() : "-");
            }

            document.add(table);

            // Agregar totales
            document.add(new Paragraph("\n"));
            Paragraph totals = new Paragraph("Total de movimientos: " + movementList.size())
                    .setFontSize(10);
            document.add(totals);

            document.close();
            log.info("Reporte de movimientos generado exitosamente");

        } catch (Exception ex) {
            log.error("Error generando reporte de movimientos", ex);
            throw new RuntimeException("Error generando reporte: " + ex.getMessage());
        }

        return outputStream;
    }

    @Override
    public ByteArrayOutputStream generateProductMovementsReport(Long productId, LocalDateTime startDate, 
                                                                 LocalDateTime endDate) {
        log.info("Generando reporte de movimientos del producto {}", productId);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            // Título
            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("REPORTE DE MOVIMIENTOS - " + product.getNombre())
                    .setFont(titleFont)
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            // Detalles del producto
            document.add(new Paragraph("Categoría: " + product.getCategoria().getNombre()));
            document.add(new Paragraph("SKU: " + (product.getSku() != null ? product.getSku() : "N/A")));
            document.add(new Paragraph("Stock actual: " + product.getCantidad() + " unidades"));
            document.add(new Paragraph("Período: " + startDate.format(DATE_FORMATTER) + " - " + endDate.format(DATE_FORMATTER)));
            document.add(new Paragraph("\n"));

            // Obtener movimientos
            Page<InventoryMovement> movements = movementRepository.findByProductoAndDateRange(productId, startDate, endDate, Pageable.unpaged());
            List<InventoryMovement> movementList = movements.getContent();

            if (movementList.isEmpty()) {
                document.add(new Paragraph("No hay movimientos en el período especificado."));
                document.close();
                return outputStream;
            }

            // Tabla
            Table table = new Table(UnitValue.createPercentArray(new float[]{10, 15, 15, 20, 40}));
            table.setWidth(UnitValue.createPercentValue(100));

            addHeaderCell(table, "ID");
            addHeaderCell(table, "Tipo");
            addHeaderCell(table, "Cantidad");
            addHeaderCell(table, "Usuario");
            addHeaderCell(table, "Fecha");

            for (InventoryMovement movement : movementList) {
                table.addCell(movement.getId().toString());
                table.addCell(movement.getTipoMovimiento().getCode());
                table.addCell(movement.getCantidad().toString());
                table.addCell(movement.getUsuario().getNombre());
                table.addCell(movement.getFechaCreacion().format(DATE_FORMATTER));
            }

            document.add(table);
            document.close();
            log.info("Reporte de movimientos del producto generado exitosamente");

        } catch (Exception ex) {
            log.error("Error generando reporte de movimientos del producto", ex);
            throw new RuntimeException("Error generando reporte: " + ex.getMessage());
        }

        return outputStream;
    }

    @Override
    public ByteArrayOutputStream generateInventoryReport() {
        log.info("Generando reporte de inventario");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("REPORTE DE INVENTARIO")
                    .setFont(titleFont)
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            Paragraph date = new Paragraph("Generado: " + LocalDateTime.now().format(DATE_FORMATTER))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(10);
            document.add(date);
            document.add(new Paragraph("\n"));

            List<Product> products = productRepository.findAll();

            if (products.isEmpty()) {
                document.add(new Paragraph("No hay productos en el inventario."));
                document.close();
                return outputStream;
            }

            Table table = new Table(UnitValue.createPercentArray(new float[]{10, 20, 10, 10, 10, 10, 30}));
            table.setWidth(UnitValue.createPercentValue(100));

            addHeaderCell(table, "ID");
            addHeaderCell(table, "Nombre");
            addHeaderCell(table, "Cantidad");
            addHeaderCell(table, "Mínimo");
            addHeaderCell(table, "Precio");
            addHeaderCell(table, "Categoría");
            addHeaderCell(table, "Estado");

            for (Product product : products) {
                table.addCell(product.getId().toString());
                table.addCell(product.getNombre());
                table.addCell(product.getCantidad().toString());
                table.addCell(product.getCantidadMinima().toString());
                table.addCell("$" + product.getPrecio());
                table.addCell(product.getCategoria().getNombre());
                String estado = product.getActivo() ? "Activo" : "Inactivo";
                if (product.isStockBajo()) {
                    estado += " - ⚠️ BAJO";
                }
                table.addCell(estado);
            }

            document.add(table);
            document.close();
            log.info("Reporte de inventario generado exitosamente");

        } catch (Exception ex) {
            log.error("Error generando reporte de inventario", ex);
            throw new RuntimeException("Error generando reporte: " + ex.getMessage());
        }

        return outputStream;
    }

    @Override
    public ByteArrayOutputStream generateLowStockReport() {
        log.info("Generando reporte de productos con stock bajo");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("REPORTE DE PRODUCTOS CON STOCK BAJO")
                    .setFont(titleFont)
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            document.add(new Paragraph("\n"));

            Page<Product> products = productRepository.findLowStockProducts(Pageable.unpaged());

            if (products.isEmpty()) {
                document.add(new Paragraph("¡Excelente! No hay productos con stock bajo."));
                document.close();
                return outputStream;
            }

            Table table = new Table(UnitValue.createPercentArray(new float[]{15, 25, 15, 15, 15, 15}));
            table.setWidth(UnitValue.createPercentValue(100));

            addHeaderCell(table, "ID");
            addHeaderCell(table, "Producto");
            addHeaderCell(table, "Stock");
            addHeaderCell(table, "Mínimo");
            addHeaderCell(table, "Diferencia");
            addHeaderCell(table, "Categoría");

            for (Product product : products) {
                int difference = product.getCantidadMinima() - product.getCantidad();
                table.addCell(product.getId().toString());
                table.addCell(product.getNombre());
                table.addCell(product.getCantidad().toString());
                table.addCell(product.getCantidadMinima().toString());
                table.addCell("-" + difference);
                table.addCell(product.getCategoria().getNombre());
            }

            document.add(table);
            document.close();
            log.info("Reporte de stock bajo generado exitosamente");

        } catch (Exception ex) {
            log.error("Error generando reporte de stock bajo", ex);
            throw new RuntimeException("Error generando reporte: " + ex.getMessage());
        }

        return outputStream;
    }

    @Override
    public ByteArrayOutputStream generateUsersReport() {
        log.info("Generando reporte de usuarios");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("REPORTE DE USUARIOS REGISTRADOS")
                    .setFont(titleFont)
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            document.add(new Paragraph("\n"));

            List<User> users = userRepository.findAll();

            if (users.isEmpty()) {
                document.add(new Paragraph("No hay usuarios registrados."));
                document.close();
                return outputStream;
            }

            Table table = new Table(UnitValue.createPercentArray(new float[]{10, 20, 20, 15, 15, 20}));
            table.setWidth(UnitValue.createPercentValue(100));

            addHeaderCell(table, "ID");
            addHeaderCell(table, "Nombre");
            addHeaderCell(table, "Email");
            addHeaderCell(table, "Rol");
            addHeaderCell(table, "Estado");
            addHeaderCell(table, "Fecha Registro");

            for (User user : users) {
                table.addCell(user.getId().toString());
                table.addCell(user.getNombre());
                table.addCell(user.getEmail());
                table.addCell(user.getRole().getDescription());
                String estado = user.getBaneado() ? "Baneado" : (user.getActivo() ? "Activo" : "Inactivo");
                table.addCell(estado);
                table.addCell(user.getFechaCreacion().format(DATE_FORMATTER));
            }

            document.add(table);
            document.close();
            log.info("Reporte de usuarios generado exitosamente");

        } catch (Exception ex) {
            log.error("Error generando reporte de usuarios", ex);
            throw new RuntimeException("Error generando reporte: " + ex.getMessage());
        }

        return outputStream;
    }

    @Override
    public ByteArrayOutputStream generateMovementsByTypeReport(MovementTypeEnum tipoMovimiento, 
                                                               LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generando reporte de movimientos por tipo: {}", tipoMovimiento);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("REPORTE DE " + tipoMovimiento.getDescription())
                    .setFont(titleFont)
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            document.add(new Paragraph("Período: " + startDate.format(DATE_FORMATTER) + " - " + endDate.format(DATE_FORMATTER)));
            document.add(new Paragraph("\n"));

            Page<InventoryMovement> movements = movementRepository.findByTipoMovimiento(tipoMovimiento, Pageable.unpaged());

            if (movements.isEmpty()) {
                document.add(new Paragraph("No hay movimientos de este tipo en el período especificado."));
                document.close();
                return outputStream;
            }

            Table table = new Table(UnitValue.createPercentArray(new float[]{10, 20, 15, 15, 40}));
            table.setWidth(UnitValue.createPercentValue(100));

            addHeaderCell(table, "ID");
            addHeaderCell(table, "Producto");
            addHeaderCell(table, "Cantidad");
            addHeaderCell(table, "Usuario");
            addHeaderCell(table, "Fecha");

            for (InventoryMovement movement : movements) {
                table.addCell(movement.getId().toString());
                table.addCell(movement.getProducto().getNombre());
                table.addCell(movement.getCantidad().toString());
                table.addCell(movement.getUsuario().getNombre());
                table.addCell(movement.getFechaCreacion().format(DATE_FORMATTER));
            }

            document.add(table);
            document.close();

        } catch (Exception ex) {
            log.error("Error generando reporte de movimientos por tipo", ex);
            throw new RuntimeException("Error generando reporte: " + ex.getMessage());
        }

        return outputStream;
    }

    @Override
    public ByteArrayOutputStream generateUserActivityReport(Long userId) {
        log.info("Generando reporte de actividad del usuario {}", userId);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("REPORTE DE ACTIVIDAD - " + user.getNombre())
                    .setFont(titleFont)
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            document.add(new Paragraph("Email: " + user.getEmail()));
            document.add(new Paragraph("Rol: " + user.getRole().getDescription()));
            document.add(new Paragraph("Fecha de Registro: " + user.getFechaCreacion().format(DATE_FORMATTER)));
            document.add(new Paragraph("\n"));

            Page<InventoryMovement> movements = movementRepository.findByUsuarioId(userId, Pageable.unpaged());

            if (movements.isEmpty()) {
                document.add(new Paragraph("Este usuario no ha registrado movimientos."));
                document.close();
                return outputStream;
            }

            Table table = new Table(UnitValue.createPercentArray(new float[]{15, 20, 15, 20, 30}));
            table.setWidth(UnitValue.createPercentValue(100));

            addHeaderCell(table, "ID Movimiento");
            addHeaderCell(table, "Producto");
            addHeaderCell(table, "Tipo");
            addHeaderCell(table, "Cantidad");
            addHeaderCell(table, "Fecha");

            for (InventoryMovement movement : movements) {
                table.addCell(movement.getId().toString());
                table.addCell(movement.getProducto().getNombre());
                table.addCell(movement.getTipoMovimiento().getCode());
                table.addCell(movement.getCantidad().toString());
                table.addCell(movement.getFechaCreacion().format(DATE_FORMATTER));
            }

            document.add(table);

            Paragraph total = new Paragraph("\nTotal de movimientos: " + movements.getContent().size())
                    .setFontSize(10);
            document.add(total);

            document.close();
            log.info("Reporte de actividad del usuario generado exitosamente");

        } catch (Exception ex) {
            log.error("Error generando reporte de actividad", ex);
            throw new RuntimeException("Error generando reporte: " + ex.getMessage());
        }

        return outputStream;
    }

    @Override
    public String getReportFileName(String reportType) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return "reporte_" + reportType + "_" + timestamp + ".pdf";
    }

    /**
     * Agrega una celda de encabezado a la tabla
     */
    private void addHeaderCell(Table table, String content) {
        try {
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Cell cell = new Cell()
                    .add(new Paragraph(content).setFont(boldFont).setFontSize(10))
                    .setTextAlignment(TextAlignment.CENTER);
            table.addCell(cell);
        } catch (Exception ex) {
            table.addCell(content);
        }
    }
}

