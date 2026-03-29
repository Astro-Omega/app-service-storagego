package com.parallex.storagego.repository;

import com.parallex.storagego.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repositorio para la entidad Notificación
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUsuarioId(Long usuarioId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.usuario.id = :usuarioId AND n.leida = false")
    Page<Notification> findUnreadNotifications(@Param("usuarioId") Long usuarioId, Pageable pageable);

    long countByUsuarioIdAndLeidaFalse(Long usuarioId);

    void deleteByUsuarioId(Long usuarioId);
}

