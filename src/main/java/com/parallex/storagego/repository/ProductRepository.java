package com.parallex.storagego.repository;

import com.parallex.storagego.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Repositorio para la entidad Producto
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    @Query("SELECT p FROM Product p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Product> searchProducts(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.categoria.id = :categoriaId AND p.activo = true")
    Page<Product> findByCategory(@Param("categoriaId") Long categoriaId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.precio BETWEEN :minPrice AND :maxPrice AND p.activo = true")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice,
                                   @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.cantidad < p.cantidadMinima AND p.activo = true")
    Page<Product> findLowStockProducts(Pageable pageable);

    Page<Product> findByActivo(Boolean activo, Pageable pageable);

    boolean existsBySku(String sku);
}

