package com.parallex.storagego.service;

import com.parallex.storagego.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

/**
 * Interfaz del servicio de Producto
 */
public interface ProductService {

    /**
     * Obtiene un producto por su ID
     */
    ProductDto getProductById(Long id);

    /**
     * Obtiene todos los productos activos
     */
    Page<ProductDto> getAllActiveProducts(Pageable pageable);

    /**
     * Busca productos por término de búsqueda
     */
    Page<ProductDto> searchProducts(String searchTerm, Pageable pageable);

    /**
     * Filtra productos por categoría
     */
    Page<ProductDto> getProductsByCategory(Long categoryId, Pageable pageable);

    /**
     * Filtra productos por rango de precio
     */
    Page<ProductDto> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * Obtiene productos con stock bajo
     */
    Page<ProductDto> getLowStockProducts(Pageable pageable);

    /**
     * Crea un nuevo producto
     */
    ProductDto createProduct(ProductDto productDto);

    /**
     * Actualiza un producto existente
     */
    ProductDto updateProduct(Long id, ProductDto productDto);

    /**
     * Incrementa el stock de un producto
     */
    ProductDto increaseStock(Long id, Integer cantidad, String descripcion);

    /**
     * Reduce el stock de un producto
     */
    ProductDto reduceStock(Long id, Integer cantidad, String descripcion);

    /**
     * Desactiva un producto (soft delete)
     */
    void deactivateProduct(Long id);

    /**
     * Activa un producto
     */
    ProductDto activateProduct(Long id);

    /**
     * Obtiene el total de productos en stock
     */
    Integer getTotalStock(Long productId);

    /**
     * Verifica si existe un SKU
     */
    boolean existsBySku(String sku);

    /**
     * Obtiene los productos críticos (stock bajo)
     */
    Page<ProductDto> getCriticalStockProducts(Pageable pageable);
}

