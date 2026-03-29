package com.parallex.storagego.repository;

import com.parallex.storagego.entity.InventoryMovement;
import com.parallex.storagego.entity.enums.MovementTypeEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * Repositorio para la entidad Movimiento de Inventario
 */
@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, Long> {

    Page<InventoryMovement> findByProductoId(Long productoId, Pageable pageable);

    Page<InventoryMovement> findByUsuarioId(Long usuarioId, Pageable pageable);

    Page<InventoryMovement> findByTipoMovimiento(MovementTypeEnum tipoMovimiento, Pageable pageable);

    @Query("SELECT im FROM InventoryMovement im WHERE im.fechaCreacion BETWEEN :startDate AND :endDate")
    Page<InventoryMovement> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate, Pageable pageable);

    @Query("SELECT im FROM InventoryMovement im WHERE im.producto.id = :productoId " +
            "AND im.fechaCreacion BETWEEN :startDate AND :endDate")
    Page<InventoryMovement> findByProductoAndDateRange(@Param("productoId") Long productoId,
                                                       @Param("startDate") LocalDateTime startDate,
                                                       @Param("endDate") LocalDateTime endDate, Pageable pageable);
}

