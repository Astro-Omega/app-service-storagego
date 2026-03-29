package com.parallex.storagego.controller;

import com.parallex.storagego.dto.ApiResponse;
import com.parallex.storagego.dto.ProductDto;
import com.parallex.storagego.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Controlador REST para gestión de productos
 */
@Slf4j
@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestión de productos del almacén")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Obtiene un producto por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<ApiResponse<ProductDto>> getProductById(@PathVariable Long id) {
        log.debug("Obteniendo producto con ID: {}", id);
        ProductDto product = productService.getProductById(id);
        return new ResponseEntity<>(ApiResponse.success(product), HttpStatus.OK);
    }

    /**
     * Obtiene todos los productos activos
     */
    @GetMapping
    @Operation(summary = "Listar productos activos")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> getAllProducts(Pageable pageable) {
        log.debug("Obteniendo todos los productos activos");
        Page<ProductDto> products = productService.getAllActiveProducts(pageable);
        return new ResponseEntity<>(ApiResponse.success(products), HttpStatus.OK);
    }

    /**
     * Busca productos
     */
    @GetMapping("/buscar")
    @Operation(summary = "Buscar productos")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> searchProducts(
            @RequestParam String searchTerm, Pageable pageable) {
        log.debug("Buscando productos con término: {}", searchTerm);
        Page<ProductDto> products = productService.searchProducts(searchTerm, pageable);
        return new ResponseEntity<>(ApiResponse.success(products), HttpStatus.OK);
    }

    /**
     * Filtra productos por categoría
     */
    @GetMapping("/categoria/{categoryId}")
    @Operation(summary = "Obtener productos por categoría")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> getProductsByCategory(
            @PathVariable Long categoryId, Pageable pageable) {
        log.debug("Obteniendo productos de categoría: {}", categoryId);
        Page<ProductDto> products = productService.getProductsByCategory(categoryId, pageable);
        return new ResponseEntity<>(ApiResponse.success(products), HttpStatus.OK);
    }

    /**
     * Filtra productos por rango de precio
     */
    @GetMapping("/precio")
    @Operation(summary = "Obtener productos por rango de precio")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice, @RequestParam BigDecimal maxPrice, Pageable pageable) {
        log.debug("Obteniendo productos en rango de precio: {} - {}", minPrice, maxPrice);
        Page<ProductDto> products = productService.getProductsByPriceRange(minPrice, maxPrice, pageable);
        return new ResponseEntity<>(ApiResponse.success(products), HttpStatus.OK);
    }

    /**
     * Obtiene productos con stock bajo
     */
    @GetMapping("/stock-bajo")
    @Operation(summary = "Obtener productos con stock bajo")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> getLowStockProducts(Pageable pageable) {
        log.debug("Obteniendo productos con stock bajo");
        Page<ProductDto> products = productService.getLowStockProducts(pageable);
        return new ResponseEntity<>(ApiResponse.success(products), HttpStatus.OK);
    }

    /**
     * Crea un nuevo producto
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear nuevo producto")
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(@Valid @RequestBody ProductDto productDto) {
        log.info("Creando nuevo producto: {}", productDto.getNombre());
        ProductDto createdProduct = productService.createProduct(productDto);
        return new ResponseEntity<>(
                ApiResponse.success("Producto creado exitosamente", createdProduct),
                HttpStatus.CREATED
        );
    }

    /**
     * Actualiza un producto
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar producto")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable Long id, @Valid @RequestBody ProductDto productDto) {
        log.info("Actualizando producto con ID: {}", id);
        ProductDto updatedProduct = productService.updateProduct(id, productDto);
        return new ResponseEntity<>(
                ApiResponse.success("Producto actualizado", updatedProduct),
                HttpStatus.OK
        );
    }

    /**
     * Incrementa el stock de un producto
     */
    @PostMapping("/{id}/aumentar-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Aumentar stock de producto")
    public ResponseEntity<ApiResponse<ProductDto>> increaseStock(
            @PathVariable Long id, @RequestParam Integer cantidad, @RequestParam(required = false) String descripcion) {
        log.info("Incrementando stock del producto {}", id);
        ProductDto product = productService.increaseStock(id, cantidad, descripcion != null ? descripcion : "Entrada de stock");
        return new ResponseEntity<>(ApiResponse.success("Stock aumentado", product), HttpStatus.OK);
    }

    /**
     * Reduce el stock de un producto
     */
    @PostMapping("/{id}/reducir-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Reducir stock de producto")
    public ResponseEntity<ApiResponse<ProductDto>> reduceStock(
            @PathVariable Long id, @RequestParam Integer cantidad, @RequestParam(required = false) String descripcion) {
        log.info("Reduciendo stock del producto {}", id);
        ProductDto product = productService.reduceStock(id, cantidad, descripcion != null ? descripcion : "Salida de stock");
        return new ResponseEntity<>(ApiResponse.success("Stock reducido", product), HttpStatus.OK);
    }

    /**
     * Desactiva un producto
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar producto")
    public ResponseEntity<ApiResponse<String>> deactivateProduct(@PathVariable Long id) {
        log.warn("Desactivando producto con ID: {}", id);
        productService.deactivateProduct(id);
        return new ResponseEntity<>(
                ApiResponse.success("Producto desactivado"),
                HttpStatus.OK
        );
    }

    /**
     * Activa un producto
     */
    @PostMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activar producto")
    public ResponseEntity<ApiResponse<ProductDto>> activateProduct(@PathVariable Long id) {
        log.info("Activando producto con ID: {}", id);
        ProductDto product = productService.activateProduct(id);
        return new ResponseEntity<>(
                ApiResponse.success("Producto activado", product),
                HttpStatus.OK
        );
    }

    /**
     * Obtiene el stock total de un producto
     */
    @GetMapping("/{id}/stock")
    @Operation(summary = "Obtener stock de producto")
    public ResponseEntity<ApiResponse<Integer>> getTotalStock(@PathVariable Long id) {
        log.debug("Obteniendo stock del producto {}", id);
        Integer stock = productService.getTotalStock(id);
        return new ResponseEntity<>(ApiResponse.success(stock), HttpStatus.OK);
    }
}

